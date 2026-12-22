# Travel expenses with MEAK

Record a business trip, upload receipts and submit an expense report for approval. Open a second browser as the manager to see how the traveler receives a decision without reloading the page. The example uses [MEAK Boot 0.5.0](https://meak.dev/) and has a German interface.

![Anna’s trips with draft, submitted and approved expense reports](docs/reisekosten.png)

## Run locally

Install JDK 25. The repository includes the Gradle wrapper. On first start, choose a password for the demo accounts. In Bash or Zsh, run the following commands and enter the password when `read` waits for input.

```sh
read -s REISEKOSTEN_DEMO_PASSWORD
REISEKOSTEN_DEMO_PASSWORD="$REISEKOSTEN_DEMO_PASSWORD" ./gradlew meakRun
unset REISEKOSTEN_DEMO_PASSWORD
```

## Try the approval workflow

1. Sign in as **anna** on [Meine Reisen](http://localhost:8080/trips.html) (My trips). Choose **Neue Reise** to create a draft. Open the trip and add an expense with a fictional PDF, PNG or JPEG receipt of up to 5 MiB. Select **Ausgabe speichern** to save the expense, then **Zur Genehmigung einreichen** to submit the report. Leave Anna’s window open.
2. In a private browser window, sign in as **vera** on [Genehmigungen](http://localhost:8080/genehmigungen.html) (Approvals). Choose **Ablehnen** to reject the report and give a reason. Switch back to Anna’s window, correct the report and resubmit it. As Vera, choose **Genehmigen** to approve it.
3. As Anna, filter the [Übersicht](http://localhost:8080/uebersicht.html) (Overview) by month and status. Monthly totals use the receipt date. Choose November or December 2026 to see the sample expenses.
4. Sign in as **ben** to verify that he has his own trip list and cannot see Anna’s drafts.

## Code guide

- [TripFormFrontlet](src/main/java/de/example/reisekosten/trip/TripFormFrontlet.java) binds the form. [TripMapper](src/main/java/de/example/reisekosten/trip/TripMapper.java) uses MapStruct to copy only editable fields.
- [TripServiceImpl](src/main/java/de/example/reisekosten/trip/TripServiceImpl.java) checks ownership, status, trip dates and receipts. [TripRepository](src/main/java/de/example/reisekosten/trip/TripRepository.java) filters records in SQL.
- [ApprovalListFrontlet](src/main/java/de/example/reisekosten/trip/ApprovalListFrontlet.java) requires the manager role. Refresh events update the lists in open browsers.
- [TripsPageTest](src/test/java/de/example/reisekosten/trip/TripsPageTest.java) tests the user interface and account isolation with an in-memory H2 database.

## Validate and test

```sh
./gradlew meakValidate test
```

## Scope and local data

Use fictional records and receipts only. All three demo accounts share the initial password. Existing passwords survive restarts. Keep the H2 database and receipt files under `data/` private. A production deployment would need its own user management and receipt storage policies.
