"""Import the supplied catalog using Firebase Admin credentials (never commit credentials)."""
import argparse
import json
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
p = argparse.ArgumentParser()
p.add_argument('--project', required=True, help='Firebase project ID')
p.add_argument('--images', type=Path, default=ROOT / 'scripts' / 'image_urls.json')
p.add_argument('--dry-run', action='store_true')
args = p.parse_args()
images = json.loads(args.images.read_text(encoding='utf-8')) if args.images.exists() else {}
credits_path = ROOT / 'scripts' / 'image_credits.json'
credits = json.loads(credits_path.read_text(encoding='utf-8')) if credits_path.exists() else {}
catalog = json.loads((ROOT / 'app/src/main/assets/dados-categorias-ahp-topsis.json').read_text(encoding='utf-8'))['categories']
for category in catalog:
    category['pairwiseMatrix'] = [{'row': row} for row in category['pairwiseMatrix']]
    for product in category['products']:
        url = images.get(category['id'], {}).get(product['id'])
        if url and not url.startswith('https://'):
            raise ValueError('Use HTTPS for product images')
        if url:
            product['imageUrl'] = url
        credit = credits.get(category['id'], {}).get(product['id'], {})
        if credit:
            product['imageCredit'] = credit.get('credit')
            product['imageSourceUrl'] = credit.get('sourceUrl')
if args.dry_run:
    print(json.dumps(catalog, ensure_ascii=False, indent=2))
else:
    import firebase_admin
    from firebase_admin import firestore
    firebase_admin.initialize_app(options={'projectId': args.project})
    db = firestore.client()
    batch = db.batch()
    for category in catalog:
        batch.set(db.collection('categories').document(category['id']), category)
    batch.commit()
    print(f'{len(catalog)} categorias importadas para {args.project}.')
