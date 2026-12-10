"""Copy public Firestore image metadata into local CompareAI JSON files."""
import argparse
import json
from pathlib import Path
from urllib.parse import quote, urlparse
from urllib.request import urlopen

ROOT = Path(__file__).resolve().parents[1]
FIELDS = ('imageUrl', 'imageCredit', 'imageSourceUrl')
ASSET = 'app/src/main/assets/dados-categorias-ahp-topsis.json'
DOC = 'docs/catalogo-firestore.json'
URLS = 'scripts/image_urls.json'
CREDITS = 'scripts/image_credits.json'


def read_json(path):
    return json.loads((ROOT / path).read_text(encoding='utf-8'))


def fetch_images(project, category_id):
    endpoint = (f'https://firestore.googleapis.com/v1/projects/{quote(project, safe="")}'
                f'/databases/(default)/documents/categories/{quote(category_id, safe="")}')
    with urlopen(endpoint, timeout=30) as response:
        document = json.load(response)
    result = {}
    for item in document['fields']['products']['arrayValue']['values']:
        fields = item['mapValue']['fields']
        pid = fields['id']['stringValue']
        if pid in result:
            raise ValueError(f'ID duplicado: {category_id}/{pid}')
        data = {key: fields[key]['stringValue'] for key in FIELDS}
        for key in ('imageUrl', 'imageSourceUrl'):
            parsed = urlparse(data[key])
            if parsed.scheme != 'https' or not parsed.netloc:
                raise ValueError(f'URL invalida: {category_id}/{pid}/{key}')
        if not data['imageCredit'].strip():
            raise ValueError(f'Credito vazio: {category_id}/{pid}')
        result[pid] = data
    return result


def update_catalog(categories, remote):
    if len(categories) != 4 or {c['id'] for c in categories} != set(remote):
        raise ValueError('Categorias divergentes do catalogo esperado.')
    for category in categories:
        products = category['products']
        images = remote[category['id']]
        if len(products) != 4 or {p['id'] for p in products} != set(images):
            raise ValueError(f'Produtos divergentes: {category["id"]}')
        for product in products:
            product.update(images[product['id']])


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--project', required=True)
    parser.add_argument('--dry-run', action='store_true')
    args = parser.parse_args()
    asset = read_json(ASSET)
    docs = read_json(DOC)
    urls = read_json(URLS)
    credits = read_json(CREDITS)
    remote = {}
    for category in asset['categories']:
        cid = category['id']
        remote[cid] = fetch_images(args.project, cid)
    update_catalog(asset['categories'], remote)
    update_catalog(docs, remote)
    for cid, products in remote.items():
        for pid, data in products.items():
            urls[cid][pid] = data['imageUrl']
            credits[cid][pid]['credit'] = data['imageCredit']
            credits[cid][pid]['sourceUrl'] = data['imageSourceUrl']
            print(f'OK: {cid}/{pid}')
    payloads = {ASSET: asset, DOC: docs, URLS: urls, CREDITS: credits}
    if args.dry_run:
        print('Simulacao concluida: 16 produtos lidos. Nenhum arquivo alterado.')
        return
    for path, content in payloads.items():
        target = ROOT / path
        temporary = target.with_suffix('.json.tmp')
        temporary.write_text(json.dumps(content, ensure_ascii=False, indent=2) + '\n', encoding='utf-8')
        temporary.replace(target)
    print('16 produtos sincronizados em 4 arquivos locais. Firestore nao alterado.')


if __name__ == '__main__':
    main()
