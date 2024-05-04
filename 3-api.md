**Mobile Development 2023/24 Portfolio**
# API description

Student ID: `22005519`

_Complete the information above and then write your 300-word API description here.__

For navigation, I decided to use buttons as they made use of the empty space underneath the map container. However, a bottom navigation would allow me to reuse the code in every new activity, saving time and resources potentially making the app run more smoothly.

I have also utilized many features of the Android API. These include the Google Location Services, also known as the FusedLocationProviderApi. This API has allowed me to accurately read the user's current location and handle permissions for it seamlessly. It is the best choice for my map feature because of many advantages. These include simplicity, versatility, and power efficiency. Requiring only periodic location updates with negligible power impact (Gonzalez, n.d).

Another API I have used in my application is the NewsAPI. This was implemented using a RecyclerView, another Android API. Using Retrofit, I made a HTTP request to the NewsAPI to extract the news articles as objects with data classes. This allowed me to map each field from the object into respective image and TextViews. These views are then inflated and have information bound to them for each article in the list. The NewsAPI is probably the best API for data extraction, as it is a simple and easy-to-use REST API that extracts current and historic news articles from worldwide sources (Kaur, 2024).

For the map and information within it. I used and setup a Google Cloud Services account to retrieve a usable api key. Using these meant that i could use the same api key for both API when initializing them in my activities. The Places API allowed me to send an okHTTP request to the nearbyURL that returns a json block of locations found that can be handled and split into information needed to place them on the map object.

### References

- Kaur, P. 2024. Determining the Best News API. Available from: https://newsdata.io/blog/determining-best-news-api/ [Accessed: 1 May 2024].
- Gonzalez, D. n.d. Android Developer's Guide to Google Location Services API. Available from: https://www.toptal.com/android/android-developers-guide-to-google-location-services-api [Accessed: 1 May 2024].



