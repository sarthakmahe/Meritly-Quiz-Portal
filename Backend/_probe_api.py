import json
import urllib.request
import urllib.error

req = urllib.request.Request(
    "http://localhost:8080/auth/login",
    data=json.dumps({"username": "admin", "password": "Admin@123"}).encode(),
    headers={"Content-Type": "application/json"},
    method="POST",
)
login = json.loads(urllib.request.urlopen(req).read().decode())
token = login["token"]
print("token ok", len(token))
headers = {"Authorization": "Bearer " + token, "Content-Type": "application/json"}

tests = [
    ("GET", "http://localhost:8080/category/", None),
    ("POST", "http://localhost:8080/category/", json.dumps({"title": "Math", "description": "d"}).encode()),
    ("POST", "http://localhost:8080/category", json.dumps({"title": "Math2", "description": "d"}).encode()),
    ("POST", "http://localhost:8080/quiz/", json.dumps({
        "title": "Q1", "description": "d", "maxMarks": "10",
        "numberOfQuestions": "5", "active": True, "category": {"cid": 1}
    }).encode()),
]

for method, url, data in tests:
    r = urllib.request.Request(url, data=data, headers=headers, method=method)
    try:
        resp = urllib.request.urlopen(r)
        body = resp.read()[:300]
        print(method, url, resp.status, body)
    except urllib.error.HTTPError as e:
        print(method, url, "ERR", e.code, e.read()[:200])
