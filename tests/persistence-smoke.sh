#!/bin/sh
set -eu
root=$(CDPATH= cd -- "$(dirname -- "$0")/.." && pwd)
tmp=$(mktemp -d)
trap 'rm -rf "$tmp"' EXIT
cd "$root"
mkdir "$tmp/out" "$tmp/resources"
cp -r resources/data "$tmp/resources/"
find src -name '*.java' > "$tmp/sources.txt"
javac -d "$tmp/out" @"$tmp/sources.txt"
cd "$tmp"
run() { java -cp out bcu.cmp5332.bookingsystem.main.Main; }
# Two one-seat flights and an active return booking.
printf '1::OUT::Birmingham::London::2032-02-29T10:30::1::25.50\n2::RETURN::London::Birmingham::2032-03-01T12:30::1::30.00\n' > resources/data/flights.txt
printf '7::101::1::2::false\n' > resources/data/bookings.txt
printf 'listflights\naddbooking 102 2\ncancelbooking 101 2\nlistflights\naddbooking 102 2 extra\naddbooking 102 2\nexit\n' | run > roundtrip.txt
test "$(grep -c 'Capacity: 1/1' roundtrip.txt)" -eq 2
test "$(grep -c 'Capacity: 0/1' roundtrip.txt)" -eq 2
grep -q 'capacity is full' roundtrip.txt
grep -q 'Booking canceled successfully' roundtrip.txt
grep -q 'Usage: addbooking' roundtrip.txt
grep -q 'Booking added successfully' roundtrip.txt
grep -q '^7::101::1::2::true$' resources/data/bookings.txt
grep -q '^8::102::2::::false$' resources/data/bookings.txt
printf 'showcustomer 101\nshowcustomer 102\nlistflights\nexit\n' | run > restart.txt
grep -q 'Return: RETURN' restart.txt
grep -q 'Status: Canceled' restart.txt
grep -q 'Status: Active' restart.txt
test "$(grep -c 'Capacity: 1/1' restart.txt)" -eq 1
test "$(grep -c 'Capacity: 0/1' restart.txt)" -eq 1
grep -q '2032-02-29 10:30' restart.txt
# Invalid precision, non-finite prices and malformed dates must not add flights.
printf 'addflight\nSECONDS\nA\nB\n2032-02-29T10:30:59\n1\n12.00\naddflight\nPRICE\nA\nB\n2032-02-29T10:30\n1\n12.345\naddflight\nNAN\nA\nB\n2032-02-29T10:30\n1\nNaN\naddflight\nBADDATE\nA\nB\n2030-02-30T10:30\nexit\n' | run > invalid.txt
grep -q 'hours and minutes only' invalid.txt
grep -q 'two decimal places' invalid.txt
grep -q 'non-negative price' invalid.txt
grep -q 'invalid command arguments' invalid.txt
test "$(wc -l < resources/data/flights.txt)" -eq 2

# Create a new customer and flight through the interactive prompts; verify both restart.
printf 'addcustomer\nMorgan Test\n0123456789\nmorgan@example.invalid\naddcustomer\nBroken:\n0123456789\ninvalid@example.invalid\naddflight\nENDCOLON:\nA\nB\n2032-02-29T10:30\n1\n12.00\naddflight\nNEWFLIGHT\nA\nB\n2032-02-29T10:30\n2\n12.00\nshowflight 3\nexit\n' | run > new-records.txt
grep -q 'Customer added: Morgan Test' new-records.txt
grep -q 'cannot contain :: or begin/end with a colon' new-records.txt
grep -q 'Flight added: NEWFLIGHT' new-records.txt
grep -q 'positive capacity' new-records.txt
grep -q 'Flight Number: NEWFLIGHT' new-records.txt
test "$(wc -l < resources/data/flights.txt)" -eq 3
grep -q 'Morgan Test' resources/data/customers.txt
! grep -q 'Broken:' resources/data/customers.txt
printf 'listcustomers\nlistflights\nshowflight 3\nexit\n' | run > new-records-restart.txt
grep -q 'Morgan Test' new-records-restart.txt
grep -q 'Flight Number: NEWFLIGHT' new-records-restart.txt

# Invalid persistent records must fail before any file is rewritten.
cp -r resources/data good-data
check_failed_load() {
    cp -r resources/data snapshot
    if printf 'exit\n' | run > failed.txt 2>&1; then
        echo "Unexpected successful load" >&2
        exit 1
    fi
    grep -q 'Fatal error:' failed.txt
    diff -r snapshot resources/data
    rm -r snapshot resources/data
    cp -r good-data resources/data
}
printf '99::BAD::A::B::2030-02-30T10:30::1::25.00\n' >> resources/data/flights.txt
check_failed_load
printf '99::UNKNOWN::A::B::not-a-date::1::25.00\n' >> resources/data/flights.txt
check_failed_load
printf '99::999::1::::false\n' >> resources/data/bookings.txt
check_failed_load
printf '99::101::1::::maybe\n' >> resources/data/bookings.txt
check_failed_load
printf '99::101::1::::false\n99::102::1::::false\n' >> resources/data/bookings.txt
check_failed_load
echo 'PASS: return booking, cancellation of either leg, rebooking, leap date, exact precision, customer and flight creation, delimiter validation, invalid data preservation.'
