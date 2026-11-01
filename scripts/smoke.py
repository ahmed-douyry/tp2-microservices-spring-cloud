"""Integration réelle : exécuter après scripts/start.sh."""
import json, urllib.request, urllib.error, time
BASE='http://localhost:8888'
def call(path, data=None, method=None):
 req=urllib.request.Request(BASE+path, data=None if data is None else json.dumps(data).encode(), headers={'Content-Type':'application/json'},method=method)
 with urllib.request.urlopen(req,timeout=15) as response:
  raw=response.read()
  return json.loads(raw) if raw else None
for attempt in range(60):
 try:
  clients=call('/api/customers')['_embedded']['customers']
  products=call('/api/products')['_embedded']['products']
  call('/bills')
  break
 except (urllib.error.URLError, TimeoutError): time.sleep(2)
else: raise RuntimeError('Gateway indisponible après deux minutes')
products=call('/api/products')['_embedded']['products']
assert clients and products
invoice=call('/bills',{'customerId':clients[0]['id'],'lines':[{'productId':products[0]['id'],'quantity':2}]})
detail=call('/bills/'+str(invoice['id']))
assert detail['customer']['id']==clients[0]['id']
assert detail['productItems'][0]['product']['id']==products[0]['id']
assert detail['productItems'][0]['quantity']==2
assert detail['productItems'][0]['unitPrice']==products[0]['price']
assert any(b['id']==invoice['id'] for b in call('/bills?customerId='+str(clients[0]['id'])))
for path,body,status in [('/bills/999999',None,404),('/bills',{'customerId':clients[0]['id'],'lines':[]},400),('/bills',{'customerId':clients[0]['id'],'lines':[{'productId':products[0]['id'],'quantity':0}]},400)]:
 try: call(path,body)
 except urllib.error.HTTPError as error: assert error.code==status, error.code
 else: raise AssertionError('Erreur HTTP attendue')
print('OK : gateway, clients, produits, création, enrichissement Feign, filtre, erreurs 400/404')
