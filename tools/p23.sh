#!/usr/bin/env bash
B=http://localhost:8080/api
OUT=/d/gitData/AiService/tools/p23.txt; : > "$OUT"
TOKEN=$(curl -s -m10 -X POST $B/auth/login -H "Content-Type: application/json" -d '{"username":"admin","password":"123456"}' | grep -o '"token":"[^"]*"' | cut -d'"' -f4)
H="Authorization: Bearer $TOKEN"

echo "[document.generate patient1]" >> "$OUT"
curl -s -m10 -X POST "$B/document/generate?patientId=1&stage=MID" -H "$H" -w " HTTP=%{http_code}\n" >> "$OUT"
echo "[document.page]" >> "$OUT"
curl -s -m10 "$B/document/page" -H "$H" | grep -o '"total":[0-9]*\|"status":"[^"]*"\|"docType":"[^"]*"' >> "$OUT"; echo >> "$OUT"

echo "[insurance.preCheck p1 item1]" >> "$OUT"
curl -s -m10 "$B/insurance/pre-check?patientId=1&itemId=1" -H "$H" >> "$OUT"; echo >> "$OUT"
echo "[insurance.recordSheet p1]" >> "$OUT"
curl -s -m10 "$B/insurance/record-sheet/1" -H "$H" | grep -o '"name":"[^"]*"\|"part":"[^"]*"\|"itemName":"[^"]*"' | head -4 >> "$OUT"; echo >> "$OUT"

echo "[his.sync to bring consult/outpatient]" >> "$OUT"
curl -s -m15 -X POST "$B/his/sync" -H "$H" >> "$OUT"; echo >> "$OUT"

echo "[outpatient.patients]" >> "$OUT"
curl -s -m10 "$B/outpatient/patients" -H "$H" | grep -o '"name":"[^"]*"' >> "$OUT"; echo >> "$OUT"
echo "[consultation.patients]" >> "$OUT"
curl -s -m10 "$B/consultation/patients" -H "$H" | grep -o '"name":"[^"]*"' >> "$OUT"; echo >> "$OUT"

echo "[screen.board PUBLIC no token]" >> "$OUT"
curl -s -m10 "$B/screen/board" | grep -o '"inHospital":[0-9]*\|"scheduleCount":[0-9]*\|"executedCount":[0-9]*' >> "$OUT"; echo >> "$OUT"
echo "DONE" >> "$OUT"
