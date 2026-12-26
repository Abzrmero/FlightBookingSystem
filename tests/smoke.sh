#!/bin/sh
set -eu

root=$(CDPATH= cd -- "$(dirname -- "$0")/.." && pwd)
tmp=$(mktemp -d)
trap 'rm -rf "$tmp"' EXIT
cd "$root"
mkdir "$tmp/out" "$tmp/resources"
cp -r resources/data "$tmp/resources/"
# The test uses its own one-seat flight, preserving the shipped fixture.
printf '1::TEST001::Birmingham::London::2030-01-01T10:30::1::50.00\n' > "$tmp/resources/data/flights.txt"
find src -name '*.java' > "$tmp/sources.txt"
javac -d "$tmp/out" @"$tmp/sources.txt"
cd "$tmp"
run() { java -cp out bcu.cmp5332.bookingsystem.main.Main; }

printf 'addbooking\nshowflight nope\naddflight\nBAD\nBirmingham\nLondon\n2030-01-01T10:30\n0\n12\naddbooking 101 1\naddbooking 101 1\naddbooking 102 1\nshowcustomer 101\nexit\n' | run > first.txt
grep -q 'invalid command arguments' first.txt
grep -q 'positive capacity' first.txt
grep -q 'Booking added successfully' first.txt
grep -q 'already has an active booking' first.txt
grep -q 'capacity is full' first.txt
grep -q 'Status: Active' first.txt
test "$(grep -c 'Booking added successfully' first.txt)" -eq 1
test "$(wc -l < resources/data/bookings.txt)" -eq 1

printf 'listflights\nshowcustomer 101\naddbooking 102 1\ncancelbooking 101 1\naddbooking 102 1\nexit\n' | run > second.txt
grep -q 'Capacity: 1/1' second.txt
grep -q 'Status: Active' second.txt
grep -q 'capacity is full' second.txt
grep -q 'Booking canceled successfully' second.txt
grep -q 'Booking added successfully' second.txt
test "$(wc -l < resources/data/bookings.txt)" -eq 2

printf 'showcustomer 101\nshowcustomer 102\nlistflights\nexit\n' | run > third.txt
grep -q 'Status: Canceled' third.txt
grep -q 'Status: Active' third.txt
grep -q 'Capacity: 1/1' third.txt
# EOF should also close cleanly.
run < /dev/null | grep -q 'Goodbye!'
echo 'PASS: console validation, capacity, duplicate prevention, cancellation and restart persistence.'
