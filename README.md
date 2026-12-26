# Spring Boot · Practice — intentional defects

JDK 17 and Maven 3.8+, Python 3 for checks. Read src/main/java/demo/*Controller.java → Store.java (H2). Run from the repository root.

~~~sh
mvn -B -q package
java -jar target/lab-1.jar
~~~

## Nine debugging labs · 55 HTTP cases

Original simulations inspired by [candidate reports](https://www.fastprep.io/experience/amazon-oa-2026-5iyv0doc7n). The fixture values, routes, thresholds and response shapes are training choices. No external payments, messages or accounts. Run locally and sequentially only. Each case **clears all records in this lab**. Stop other servers on 8765 first.

In another terminal at the repository root run **python3 check.py social**, replacing social with any module below. Run **python3 check.py** for the full suite. Each cases/DOMAIN.json maps a scenario to ordered steps [action, body, status, optional JSON result]. A null expected result means an empty error body as normalized by the runner. Every command uses POST /api/DOMAIN/ACTION/ with JSON, including reads. Trace one failed step through the controller, business rules and storage. Keep tests unchanged. Allow 40–60 minutes per module.

|Module|Contract|
|---|---|
|social|Follow a user–actor pair once (201, duplicate 400). Unfollow deletes it (204, absent 404). Publishing stores a release and delivers its title to current followers of that actor only.|
|search|Only published movies. Trim and match substrings ignoring case in title, celebs or both (all). Combine genre, writer, director and inclusive year/rating bounds with AND. Return IDs in fixture order.|
|watchlist|Save movie 1 or 2 per user. Reject unknown IDs and absent removals with 404, duplicates with 400. Return saved IDs in insertion order.|
|reviews|Reject whole word spam ignoring ASCII case and punctuation, enforce 1–5 stars and two accepted submissions per user in (minute−60, minute]. Use increasing simulated minutes.|
|browse|Traverse the category tree including descendants. Normalize region, parse integer maxPrice, include equal prices. Sort by price then ID ascending.|
|workflow|Require nonblank team and title. Assign team-local keys starting at 1. Validate same-team parent, preserve optional fields, record the issue and audit event atomically. Board shows issues immediately.|
|wallet|Each user starts with 100 tokens. Require distinct users and positive integer amount and interval. List by sender. Each run processes at most one installment per due, funded plan, records both parties and advances due by the interval.|
|returns|Final-sale category then age over 30 days take priority. Otherwise sum own and linked return counts ×10, add 30 for value ≥500. Review at 40, reject at 80, otherwise approve. Include reason.|
|support|Open a ticket with nonblank title. Accept nonblank replies only on existing tickets. Keep threads separate and chronological.|

Use the supplied JSON types and valid fixture IDs unless a test specifies invalid input. The catalogs are static fixtures; publishing exercises the release/inbox store separately. This lab assumes trusted local callers and sequential commands. No production auth or concurrency guarantees.

Branches: oa-practice and oa-solution. The initial practice CI verifies that each group contains both failures and passes. Normal local checks expect all cases to pass.
