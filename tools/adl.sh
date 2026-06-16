#!/usr/bin/env bash
B=http://localhost:8080/api
OUT=/d/gitData/AiService/tools/adl.txt; : > "$OUT"
TOKEN=$(curl -s -m10 -X POST $B/auth/login -H "Content-Type: application/json" -d '{"username":"litherapist","password":"123456"}' | grep -o '"token":"[^"]*"' | cut -d'"' -f4)
H="Authorization: Bearer $TOKEN"

echo "[scales]" >> "$OUT"
curl -s -m10 "$B/assessment/scales" -H "$H" | grep -o '"scaleCode":"[^"]*"\|"scaleType":"[^"]*"' >> "$OUT"; echo >> "$OUT"

echo "[scale 1 items ids]" >> "$OUT"
ITEMS=$(curl -s -m10 "$B/assessment/scale/1/items" -H "$H")
echo "$ITEMS" | grep -o '"id":[0-9]*' | head -10 >> "$OUT"; echo >> "$OUT"

# build ADL eval payload: low scores for hard items, high for easy ones
echo "[adl-evaluate]" >> "$OUT"
IDS=$(echo "$ITEMS" | grep -o '"id":[0-9]*' | cut -d: -f2 | head -10 | tr '\n' ' ')
arr=($IDS)
# scores: feeding=10, bath=0, grooming=5, dressing=5, bowel=10, bladder=10, toilet=5, transfer=5, walk=0, stairs=0
SC=(10 0 5 5 10 10 5 5 0 0)
PAYLOAD="["
for i in "${!arr[@]}"; do
  [ $i -gt 0 ] && PAYLOAD="$PAYLOAD,"
  PAYLOAD="$PAYLOAD{\"scaleItemId\":${arr[$i]},\"score\":${SC[$i]}}"
done
PAYLOAD="$PAYLOAD]"
curl -s -m10 -X POST "$B/assessment/adl-evaluate/1" -H "$H" -H "Content-Type: application/json" -d "$PAYLOAD" \
  | grep -o '"abilityValue":[0-9.]*\|"level":"[^"]*"\|"ladderPlan":\[[^]]*\]\|"totalScore":[0-9.]*' >> "$OUT"; echo >> "$OUT"

echo "[workload]" >> "$OUT"
curl -s -m10 "$B/report/workload" -H "$H" -w "\nHTTP=%{http_code}\n" >> "$OUT"
echo "DONE" >> "$OUT"
