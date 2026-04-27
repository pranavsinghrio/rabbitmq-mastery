#!/bin/bash
# One-shot smoke test for every phase in rabbitmq-mastery.
# Usage: ./scripts/send-all.sh
# Tail the app log in another terminal: tail -F /tmp/rabbitmq-mastery.log

set -u
BASE="${BASE:-http://localhost:8080}"
H='Content-Type: application/json'

post() { curl -s -X POST "$1" -H "$H" -d "$2"; echo; }

echo "=== Phase 1: Basic Queue ==="
post "$BASE/api/v1/phase1/publish" '{"content":"phase1 test"}'

echo "=== Phase 2: Multiple Consumers (batch=6) ==="
curl -s -X POST "$BASE/api/v1/phase2/publish?count=6"; echo

echo "=== Phase 3: Work Queue — success ==="
post "$BASE/api/v1/phase3/submit" '{"task":"send-email","costMillis":1500,"shouldFail":false}'

echo "=== Phase 3: Work Queue — fail (retry once → drop) ==="
post "$BASE/api/v1/phase3/submit" '{"task":"flaky-job","costMillis":300,"shouldFail":true}'

echo "=== Phase 4: Fanout (email/sms/push) ==="
post "$BASE/api/v1/phase4/notify" '{"userId":"u-42","message":"Order shipped"}'

echo "=== Phase 5: Direct (info, warning, error) ==="
for level in info warning error; do
  post "$BASE/api/v1/phase5/log" "{\"level\":\"$level\",\"message\":\"$level event\"}"
done

echo "=== Phase 6: Topic (4 routings) ==="
for t in order.created order.payment.success user.payment.failed inventory.low; do
  post "$BASE/api/v1/phase6/publish" "{\"topic\":\"$t\",\"event\":\"$t evt\"}"
done

echo "=== Phase 7: DLQ (healthy + poison) ==="
post "$BASE/api/v1/phase7/publish" '{"content":"good","poison":false}'
post "$BASE/api/v1/phase7/publish" '{"content":"bad","poison":true}'

echo "=== Phase 8: Retry+Backoff (recover, then exhaust) ==="
post "$BASE/api/v1/phase8/send" '{"content":"flaky-A","failUntilAttempt":2}'
post "$BASE/api/v1/phase8/send" '{"content":"poison-Z","failUntilAttempt":99}'

echo "=== Phase 9: Persistence (persistent + transient) ==="
post "$BASE/api/v1/phase9/persistent" '{"content":"survives"}'
post "$BASE/api/v1/phase9/transient"  '{"content":"vanishes"}'

echo "=== Phase 10: Order/Payment/Notification ==="
post "$BASE/api/v1/orders" '{"customerEmail":"alice@example.com","amount":250}'
post "$BASE/api/v1/orders" '{"customerEmail":"bob@example.com","amount":1500}'

echo
echo "Done. Watch: tail -F /tmp/rabbitmq-mastery.log"
echo "And refresh: http://localhost:15672 (Queues / Exchanges)"
