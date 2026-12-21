# Bike Renting App

An Android app for choosing a rental bike, finding a suitable size and calculating the total price. I built it as an individual project at UiT in Narvik using Kotlin and Jetpack Compose.

The first version used a local bike catalog. I replaced it with a REST API and used Kotlin coroutines to load brands, bikes and sizing information together.

## Rental flow

1. Choose a start date, rental duration and rider profile.
2. Browse road, mountain, hybrid, gravel or children's bikes. Filter by electric or non-electric models.
3. Select a bike and review the size suggested for the rider's height. You can also choose a different size.
4. Check the rental summary and total price. **Pay now** simulates checkout, clears the selection and returns to the home screen. It does not charge a card or save a booking.

## Run locally

The repository contains the Android client. It needs a catalog API running on the development computer before the app starts. The optional demo below provides all 12 endpoints with fictional data and requires no database.

1. Clone the project and open its root folder in Android Studio.

   ```sh
   git clone https://github.com/pylita/BikeRentingApp.git
   cd BikeRentingApp
   ```

2. Install Android SDK Platform 36 and sync Gradle. The project specifies Java 21 for the Gradle daemon and a Kotlin JVM toolchain of 17.
3. Start the demo server below or use a compatible API on port 3000.
4. Run the `app` configuration on an Android Studio emulator with API 26 or newer. The emulator accesses the computer's localhost through `http://10.0.2.2:3000/`, configured in [NetworkModule.kt](app/src/main/java/com/example/bikerentingapp/di/NetworkModule.kt).

<details>
<summary>Start a local demo catalog with Python 3</summary>

Save the following as `demo_api.py` and run `python demo_api.py` (or `py demo_api.py` on Windows). Keep the terminal open while using the app. Press Ctrl+C to stop the server.

```python
import json
from http.server import BaseHTTPRequestHandler, ThreadingHTTPServer

catalog = {
    "brands": [{"id": "1", "name": "Fjord", "country": "Norway"}],
    "bikeCategories": [],
}
for i, kind in enumerate(["road", "mountain", "hybrid", "gravel", "kids"], 1):
    name = kind.title()
    catalog["bikeCategories"].append({"id": str(i), "name": name})
    catalog[kind + "Bikes"] = [
        dict(id=f"{i}-{j}", bikeCategoryId=str(i), brandId="1",
             brandModel=name + suffix, modelYear=2026,
             electric=bool(j), pricePerDay=200.0 + 100 * j)
        for j, suffix in enumerate([" Classic", " Electric"])
    ]
    if kind == "kids":
        sizes = [
            dict(id="k1", wheelSize=20, heightFrom=100, heightTo=125, ageFrom=5, ageTo=8),
            dict(id="k2", wheelSize=24, heightFrom=125, heightTo=160, ageFrom=8, ageTo=12),
        ]
    else:
        sizes = [
            dict(id="s", label="S", heightFrom=145, heightTo=170,
                 frameSizeFrom=48.0, frameSizeTo=52.0),
            dict(id="m", label="M", heightFrom=170, heightTo=185,
                 frameSizeFrom=52.0, frameSizeTo=56.0),
            dict(id="l", label="L", heightFrom=185, heightTo=210,
                 frameSizeFrom=56.0, frameSizeTo=60.0),
        ]
    catalog[kind + "BikeSizes"] = sizes

class CatalogHandler(BaseHTTPRequestHandler):
    def do_GET(self):
        key = self.path.lstrip("/")
        if key not in catalog:
            self.send_error(404)
            return
        body = json.dumps(catalog[key]).encode()
        self.send_response(200)
        self.send_header("Content-Type", "application/json")
        self.send_header("Content-Length", str(len(body)))
        self.end_headers()
        self.wfile.write(body)

print("Demo catalog available at http://127.0.0.1:3000/bikeCategories")
ThreadingHTTPServer(("127.0.0.1", 3000), CatalogHandler).serve_forever()
```

**Try it:** Select an adult rider at 175 cm, choose three days and pick Road Classic. The suggested size should be M and the total should be 600 kr on the payment screen. The sample sizes are illustrative.

</details>

## Code guide

| File | Responsibility |
| --- | --- |
| [BikeRentingApp.kt](app/src/main/java/com/example/bikerentingapp/BikeRentingApp.kt) | Connects the six screens and handles navigation and checkout. |
| [BikeRentalViewModel.kt](app/src/main/java/com/example/bikerentingapp/viewmodel/BikeRentalViewModel.kt) | Exposes UI state through StateFlow, filters bikes, matches rider height to size ranges and calculates the total. |
| [BikeRepository.kt](app/src/main/java/com/example/bikerentingapp/repository/BikeRepository.kt) | Fetches the catalog concurrently and holds it in memory. |
| [BikesApiService.kt](app/src/main/java/com/example/bikerentingapp/network/BikesApiService.kt) | Defines the Retrofit GET requests. Hilt provides the service and Kotlin serialization decodes the JSON responses. |


If the lists are empty on a fresh setup, open `http://10.0.2.2:3000/bikeCategories` in the emulator browser and check Logcat for `BikeVM`. The app loads all 12 endpoints at startup, so a single failed request can leave the catalog empty. Restart the app after correcting the server issue.
