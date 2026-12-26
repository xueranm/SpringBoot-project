# Spring Boot · Reference solution

## Practice → solution

[Compare both branch tips on GitHub](https://github.com/xueranm/SpringBoot-project/compare/oa-practice..oa-solution) · [Practice source](https://github.com/xueranm/SpringBoot-project/tree/oa-practice/src/main/java/demo/) · [Solution source](src/main/java/demo/)

Red lines are practice code. Green lines are the fix. Use two dots to compare the snapshots directly. A three-dot comparison starts at the common ancestor and may include unrelated files.

From the repository root, with no branch switch required:

~~~bash
git fetch origin
# Implementation only
git diff origin/oa-practice..origin/oa-solution -- src/main/java/demo/
# One file
git diff origin/oa-practice..origin/oa-solution -- src/main/java/demo/SocialController.java
# Compare your current local files to the answer, including unstaged edits
git diff -R origin/oa-solution -- src/main/java/demo/
~~~

Start the server using the setup instructions below. Run checks from a second terminal in the same repository. Each check resets the local lab database.

### BrowseController.java

[Before](https://github.com/xueranm/SpringBoot-project/blob/oa-practice/src/main/java/demo/BrowseController.java#L24) · [After](src/main/java/demo/BrowseController.java#L24) · [Test cases](cases/browse.json) · `python3 check.py browse`

Walk all descendants, including grandchildren. Trim and uppercase the region, include items priced exactly at the ceiling and sort by price with ID as the tie-breaker.

~~~diff
@@ -23,3 +23,3 @@
             visit(b.path("category").asText(), categories);
-            String region = b.path("region").asText().strip();
+            String region = b.path("region").asText().strip().toUpperCase(Locale.ROOT);
             int ceiling;
@@ -34,5 +34,5 @@
                 if (!p.get("regions").findValuesAsText("code").contains(region)) continue;
-                if (p.get("price").asInt() < ceiling) items.add(p);
+                if (p.get("price").asInt() <= ceiling) items.add(p);
             }
-            items.sort(Comparator.comparingInt((JsonNode p) -> p.get("id").asInt())
+            items.sort(Comparator.comparingInt((JsonNode p) -> p.get("price").asInt())
                 .thenComparingInt(p -> p.get("id").asInt()));
@@ -45,3 +45,3 @@
         if (!found.add(root)) return;
-        for (var child : fixtures.products.path("tree").path(root)) found.add(child.asText());
+        for (var child : fixtures.products.path("tree").path(root)) visit(child.asText(), found);
     }
~~~

### ReturnsController.java

[Before](https://github.com/xueranm/SpringBoot-project/blob/oa-practice/src/main/java/demo/ReturnsController.java#L22) · [After](src/main/java/demo/ReturnsController.java#L22) · [Test cases](cases/returns.json) · `python3 check.py returns`

Day 30 remains eligible. Accumulate linked counts with += so each iteration preserves earlier history. Apply the value bonus at 500 and reject at score 80, including equality.

~~~diff
@@ -21,8 +21,8 @@
                 return ok(Map.of("decision", "reject", "reason", "category"));
-            if (b.path("days").asInt() >= 30)
+            if (b.path("days").asInt() > 30)
                 return ok(Map.of("decision", "reject", "reason", "late"));
             int history = b.path("own").asInt();
-            for (var count : b.path("linked")) history = count.asInt();
+            for (var count : b.path("linked")) history += count.asInt();
-            int score = history * 10 + (b.path("value").asInt() > 500 ? 30 : 0);
+            int score = history * 10 + (b.path("value").asInt() >= 500 ? 30 : 0);
-            String decision = score > 80 ? "reject" : score >= 40 ? "review" : "approve";
+            String decision = score >= 80 ? "reject" : score >= 40 ? "review" : "approve";
             return ok(Map.of("score", score, "decision", decision, "reason", "risk"));
~~~

### ReviewsController.java

[Before](https://github.com/xueranm/SpringBoot-project/blob/oa-practice/src/main/java/demo/ReviewsController.java#L23) · [After](src/main/java/demo/ReviewsController.java#L23) · [Test cases](cases/reviews.json) · `python3 check.py reviews`

Lowercase before splitting into words so SpAm! is caught but spammer is allowed. Reject ratings above 5. Count only reviews newer than minute − 60 and reject when two are already present. At minute 60 the submission at minute 0 expires.

~~~diff
@@ -22,8 +22,8 @@
             int rating = b.path("rating").asInt();
-            var words = Arrays.asList(b.path("text").asText().split("[^a-z]+"));
+            var words = Arrays.asList(b.path("text").asText().toLowerCase(Locale.ROOT).split("[^a-z]+"));
-            if (words.contains("spam") || rating < 1 || rating > 6) return status(400);
+            if (words.contains("spam") || rating < 1 || rating > 5) return status(400);
             long count = db.rows("review").stream()
                 .filter(r -> r.get("user").equals(b.get("user")))
-                .filter(r -> r.get("minute").asInt() >= b.path("minute").asInt() - 60).count();
+                .filter(r -> r.get("minute").asInt() > b.path("minute").asInt() - 60).count();
-            if (count > 2) return status(429);
+            if (count >= 2) return status(429);
             db.save("review", b);
~~~

### SearchController.java

[Before](https://github.com/xueranm/SpringBoot-project/blob/oa-practice/src/main/java/demo/SearchController.java#L26) · [After](src/main/java/demo/SearchController.java#L26) · [Test cases](cases/search.json) · `python3 check.py search`

Skip unpublished movies first. Compare a normalized substring against the requested fields. Apply genre, writer and director together and include both endpoints of the year and rating ranges. Equal minimum and maximum values should still match.

~~~diff
@@ -25,6 +25,6 @@
             for (JsonNode m : fixtures.movies) {
-                if (false && !m.get("published").asBoolean()) continue;
+                if (!m.get("published").asBoolean()) continue;
                 var fields = scope.equals("all") ? List.of("title", "celebs") : List.of(scope);
-                if (fields.stream().noneMatch(k -> m.path(k).asText().equals(q))) continue;
+                if (fields.stream().noneMatch(k -> m.path(k).asText().toLowerCase(Locale.ROOT).contains(q))) continue;
-                if (List.of("genre").stream()
+                if (List.of("genre", "writer", "director").stream()
                         .anyMatch(k -> b.has(k) && !b.get(k).equals(m.get(k)))) continue;
@@ -32,4 +32,4 @@
                 double rating = m.get("rating").asDouble();
-                if (year <= b.path("minYear").asInt(0) || year > b.path("maxYear").asInt(9999)) continue;
+                if (year < b.path("minYear").asInt(0) || year > b.path("maxYear").asInt(9999)) continue;
-                if (rating <= b.path("minRating").asDouble(0) || rating > b.path("maxRating").asDouble(10)) continue;
+                if (rating < b.path("minRating").asDouble(0) || rating > b.path("maxRating").asDouble(10)) continue;
                 result.add(m.get("id").asInt());
~~~

### SocialController.java

[Before](https://github.com/xueranm/SpringBoot-project/blob/oa-practice/src/main/java/demo/SocialController.java#L30) · [After](src/main/java/demo/SocialController.java#L30) · [Test cases](cases/social.json) · `python3 check.py social`

Check the exact user–actor pair before writing. One existing match is enough for 400. Persist a new follow, return 404 for an absent unfollow, and delete the matching row on success. After saving a release, call the notification service so only current followers get the title. Reading the database alone has no side effect.

~~~diff
@@ -29,8 +29,8 @@
             case "follow":
-                if (links.size() > 1) return status(400);
+                if (match.isPresent()) return status(400);
-                db.rows("follow");
+                db.save("follow", b);
                 return status(201);
             case "unfollow":
-                if (match.isEmpty()) return status(400);
+                if (match.isEmpty()) return status(404);
-                db.rows("follow");
+                db.remove(match.get());
                 return status(204);
@@ -38,3 +38,3 @@
                 db.save("release", b);
-                db.rows("notice");
+                notifications.notifyFollowers(actor, b.path("title").asText());
                 return status(201);
~~~

### SupportController.java

[Before](https://github.com/xueranm/SpringBoot-project/blob/oa-practice/src/main/java/demo/SupportController.java#L24) · [After](src/main/java/demo/SupportController.java#L24) · [Test cases](cases/support.json) · `python3 check.py support`

Store tickets and replies under the same names used by thread reads. Reject whitespace-only replies. A successful create response should be followed by a readable ticket and an ordered conversation.

~~~diff
@@ -23,3 +23,3 @@
             int number = db.rows("ticket").size() + 1;
-            db.save("draft", b.put("number", number));
+            db.save("ticket", b.put("number", number));
             return ResponseEntity.status(201).body(number);
@@ -29,4 +29,4 @@
         if (action.equals("reply")) {
-            if (b.path("text").asText("").isEmpty()) return status(400);
+            if (b.path("text").asText("").isBlank()) return status(400);
-            db.save("draftReply", b);
+            db.save("reply", b);
             return status(201);
~~~

### WalletController.java

[Before](https://github.com/xueranm/SpringBoot-project/blob/oa-practice/src/main/java/demo/WalletController.java#L22) · [After](src/main/java/demo/WalletController.java#L22) · [Test cases](cases/wallet.json) · `python3 check.py wallet`

Reject zero amounts, scope plans to their sender and skip future or underfunded payments. On the due day an exact balance is sufficient. Persist the advanced due date so a later run sees the change.

~~~diff
@@ -21,3 +21,3 @@
         if (action.equals("schedule")) {
-            if (b.get("sender").equals(b.get("receiver")) || b.path("amount").asInt() < 0
+            if (b.get("sender").equals(b.get("receiver")) || b.path("amount").asInt() <= 0
                     || b.path("interval").asInt() <= 0) return status(400);
@@ -27,3 +27,3 @@
         if (action.equals("list")) {
-            var plans = db.rows("plan").stream().toList();
+            var plans = db.rows("plan").stream().filter(p -> p.get("sender").equals(b.get("sender"))).toList();
             plans.forEach(p -> p.remove("_id"));
@@ -33,7 +33,7 @@
             for (var p : db.rows("plan")) {
-                if (p.get("due").asInt() >= b.path("day").asInt()
+                if (p.get("due").asInt() > b.path("day").asInt()
-                        || balance(p.get("sender")) > p.get("amount").asInt()) continue;
+                        || balance(p.get("sender")) < p.get("amount").asInt()) continue;
                 db.save("transfer", p.deepCopy().retain("sender", "receiver", "amount"));
                 p.put("due", p.get("due").asInt() + p.get("interval").asInt());
-                db.rows("plan");
+                db.update(p);
             }
~~~

### WatchlistController.java

[Before](https://github.com/xueranm/SpringBoot-project/blob/oa-practice/src/main/java/demo/WatchlistController.java#L24) · [After](src/main/java/demo/WatchlistController.java#L24) · [Test cases](cases/watchlist.json) · `python3 check.py watchlist`

Unknown movies return 404. Use the caller’s identity instead of a shared guest. Detect a duplicate by the user–movie pair, return 400, and actually delete the row on removal. Verify the next list request.

~~~diff
@@ -23,7 +23,7 @@
         int movie = b.path("movie").asInt();
-        if (movie < 1 || movie > 2) return status(400);
+        if (movie < 1 || movie > 2) return status(404);
         var match = items.stream().filter(r -> r.get("movie").asInt() == movie).findFirst();
         if (action.equals("add")) {
-            if (items.size() > 1) return status(400);
+            if (match.isPresent()) return status(400);
-            db.save("saved", b.put("user", "guest"));
+            db.save("saved", b);
             return status(201);
@@ -32,3 +32,3 @@
             if (match.isEmpty()) return status(404);
-            db.rows("saved");
+            db.remove(match.get());
             return status(204);
~~~

### WorkflowController.java

[Before](https://github.com/xueranm/SpringBoot-project/blob/oa-practice/src/main/java/demo/WorkflowController.java#L28) · [After](src/main/java/demo/WorkflowController.java#L28) · [Test cases](cases/workflow.json) · `python3 check.py workflow`

Reject whitespace-only titles. Look up parents and count issues within the same team. Save to the collection read by the board. Verify that the first QA issue is QA-1 even after ENG-1 exists.

~~~diff
@@ -27,8 +27,8 @@
         if (action.equals("create")) {
-            if (team.isEmpty() || b.path("title").asText("").isEmpty()) return status(400);
+            if (team.isEmpty() || b.path("title").asText("").isBlank()) return status(400);
-            if (b.hasNonNull("parent") && db.rows("issue").stream().noneMatch(r -> r.get("key").equals(b.get("parent"))))
+            if (b.hasNonNull("parent") && issues.stream().noneMatch(r -> r.get("key").equals(b.get("parent"))))
                 return status(400);
-            String key = team + "-" + (db.rows("issue").size() + 1);
+            String key = team + "-" + (issues.size() + 1);
             b.put("team", team).put("key", key);
-            db.save("draft", b);
+            db.save("issue", b);
             db.save("audit", b.objectNode().put("key", key));
~~~

## Setup and original exercise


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
