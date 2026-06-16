#!/usr/bin/env bash
B=http://localhost:8080/api
OUT=/d/gitData/AiService/tools/e2e.txt
: > "$OUT"
TODAY=$(date +%Y-%m-%d)

login() {
  curl -s -m10 -X POST $B/auth/login -H "Content-Type: application/json" \
    -d "{\"username\":\"$1\",\"password\":\"123456\"}" | grep -o '"token":"[^"]*"' | cut -d'"' -f4
}
TOKEN=$(login zhangll)
H="Authorization: Bearer $TOKEN"
echo "today=$TODAY tokenlen=${#TOKEN}" >> "$OUT"

# 1. match all orders for patient 1
echo "[1 matchAll]" >> "$OUT"
curl -s -m10 -X POST "$B/order/match-all?patientId=1" -H "$H" >> "$OUT"; echo >> "$OUT"

# 2. create schedule for patient 1, item 1 (PT001)
echo "[2 createSchedule]" >> "$OUT"
SID=$(curl -s -m10 -X POST "$B/schedule" -H "$H" -H "Content-Type: application/json" \
  -d "{\"patientId\":1,\"therapistId\":3,\"roomId\":1,\"itemId\":1,\"orderId\":1,\"orderType\":\"LONG\",\"scheduleDate\":\"$TODAY\",\"startTime\":\"09:00\",\"duration\":40,\"treatDesc\":\"PT comprehensive\"}" \
  | grep -o '"data":[0-9]*' | cut -d: -f2)
echo "scheduleId=$SID" >> "$OUT"

# 3. conflict test: same therapist+time should conflict
echo "[3 conflictCheck same therapist 09:20]" >> "$OUT"
curl -s -m10 -X POST "$B/schedule/check-conflict" -H "$H" -H "Content-Type: application/json" \
  -d "{\"patientId\":2,\"therapistId\":3,\"roomId\":1,\"itemId\":2,\"scheduleDate\":\"$TODAY\",\"startTime\":\"09:20\",\"endTime\":\"09:50\"}" >> "$OUT"; echo >> "$OUT"

# 4. execute the schedule
echo "[4 execute]" >> "$OUT"
curl -s -m10 -X POST "$B/execution/execute" -H "$H" -H "Content-Type: application/json" \
  -d "{\"scheduleId\":$SID,\"therapistId\":3,\"treatRecord\":\"done\"}" >> "$OUT"; echo >> "$OUT"

# 5. fee monitor
echo "[5 feeMonitor]" >> "$OUT"
curl -s -m10 "$B/fee/monitor" -H "$H" | grep -o '"successCount":[0-9]*\|"failCount":[0-9]*\|"pendingCount":[0-9]*' >> "$OUT"; echo >> "$OUT"

# 6. retry failed then monitor again
echo "[6 retry]" >> "$OUT"
curl -s -m10 -X POST "$B/fee/retry" -H "$H" >> "$OUT"; echo >> "$OUT"

# 7. dashboard overview
echo "[7 overview]" >> "$OUT"
curl -s -m10 "$B/dashboard/overview" -H "$H" >> "$OUT"; echo >> "$OUT"
echo "DONE" >> "$OUT"
