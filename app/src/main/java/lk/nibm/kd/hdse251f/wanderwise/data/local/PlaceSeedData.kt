package lk.nibm.kd.hdse251f.wanderwise.data.local

import lk.nibm.kd.hdse251f.wanderwise.util.LocationUtils

object PlaceSeedData {
    fun getDefaultPlaces(): List<Place> = listOf(
        Place(
            name = "Temple of the Tooth",
            description = "Sacred Buddhist temple housing the relic of the tooth of Buddha. A UNESCO World Heritage Site and one of the most venerated places in Buddhism.",
            lat = 7.2936, lng = 80.6413,
            category = "Temple",
            address = "Sri Dalada Veediya, Kandy",
            imageUri = "https://upload.wikimedia.org/wikipedia/commons/thumb/f/f9/Sri_Dalada_Maligawa.jpg/640px-Sri_Dalada_Maligawa.jpg",
            openingTime = "5:30 AM",
            closingTime = "8:00 PM",
            dressCode = "Shoulders and knees must be covered. Remove shoes before entering.",
            safetyInfo = "Keep belongings close. Photography restrictions inside the inner shrine.",
            localPhrases = "Ayubowan (Hello), Sthuthi (Thank you)",
            transportInfo = "Bus from Kandy Central Bus Stand, or 10-min walk from Kandy Railway Station"
        ),
        Place(
            name = "Sigiriya Rock Fortress",
            description = "An ancient rock fortress and palace ruin, rising 200m above the surrounding jungle. Famous for its frescoes and mirror wall.",
            lat = 7.9570, lng = 80.7603,
            category = "Attraction",
            address = "Sigiriya, Matale District",
            imageUri = "https://upload.wikimedia.org/wikipedia/commons/thumb/4/4c/Sigiriya_%28%E0%B7%83%E0%B7%93%E0%B6%9C%E0%B7%92%E0%B6%BB%E0%B7%92%E0%B6%BA%29.jpg/640px-Sigiriya_%28%E0%B7%83%E0%B7%93%E0%B6%9C%E0%B7%92%E0%B6%BB%E0%B7%92%E0%B6%BA%29.jpg",
            openingTime = "7:00 AM",
            closingTime = "5:30 PM",
            safetyInfo = "Steep climb with metal staircases. Carry water and wear comfortable shoes. Watch for wasps near the summit.",
            transportInfo = "Bus from Dambulla (45 min), or hire a tuk-tuk. No direct train service.",
            dressCode = "Casual comfortable clothing. Sun protection recommended."
        ),
        Place(
            name = "Galle Fort",
            description = "A fortified old city built by Portuguese and extensively fortified by the Dutch during the 17th century. Charming streets, cafes, and boutiques.",
            lat = 6.0271, lng = 80.2171,
            category = "Attraction",
            address = "Galle Fort, Galle",
            imageUri = "https://upload.wikimedia.org/wikipedia/commons/thumb/2/2a/Galle_Fort_Sri_Lanka.jpg/640px-Galle_Fort_Sri_Lanka.jpg",
            openingTime = "Open 24 hours",
            closingTime = "Open 24 hours",
            safetyInfo = "Safe for walking. Watch for traffic in narrow streets.",
            transportInfo = "Direct trains from Colombo Fort (2.5 hrs). Coastal bus route available.",
            localPhrases = "Kohomada (How are you?), Meka kiiyada (How much is this?)"
        ),
        Place(
            name = "Nine Arches Bridge",
            description = "An iconic colonial-era railway bridge in the hill country. One of the best examples of colonial-era construction in Sri Lanka.",
            lat = 6.8770, lng = 81.0589,
            category = "Attraction",
            address = "Demodara, Ella",
            imageUri = "https://upload.wikimedia.org/wikipedia/commons/thumb/a/a3/Nine_Arch_Bridge_Ella_Sri_Lanka.jpg/640px-Nine_Arch_Bridge_Ella_Sri_Lanka.jpg",
            openingTime = "Open 24 hours",
            closingTime = "Open 24 hours",
            safetyInfo = "Stay off the tracks when trains approach. Slippery during rain.",
            transportInfo = "20-min walk from Ella town or a short tuk-tuk ride.",
            dressCode = "Comfortable walking shoes recommended."
        ),
        Place(
            name = "Yala National Park",
            description = "Sri Lanka's most visited wildlife park, famous for the highest density of leopards in the world. Also home to elephants, sloth bears, and crocodiles.",
            lat = 6.3728, lng = 81.5169,
            category = "Nature",
            address = "Yala, Southern Province",
            imageUri = "https://upload.wikimedia.org/wikipedia/commons/thumb/5/51/Elephants_in_Yala_National_Park_%281%29.JPG/640px-Elephants_in_Yala_National_Park_%281%29.JPG",
            openingTime = "6:00 AM",
            closingTime = "6:00 PM",
            safetyInfo = "Stay inside the jeep at all times. Follow guide instructions. Park may close during droughts.",
            transportInfo = "Hire a safari jeep from Tissamaharama (nearest town). No public transport inside.",
            localPhrases = "Aliya (Elephant), Diviya (Leopard)"
        ),
        Place(
            name = "Nuwara Eliya",
            description = "Known as 'Little England', this hill station features tea plantations, colonial bungalows, and cool mountain air at 1,868m elevation.",
            lat = 6.9497, lng = 80.7891,
            category = "Nature",
            address = "Nuwara Eliya, Central Province",
            imageUri = "https://upload.wikimedia.org/wikipedia/commons/thumb/3/3f/Tea_plantation_in_Sri_Lanka.jpg/640px-Tea_plantation_in_Sri_Lanka.jpg",
            openingTime = "Open 24 hours",
            closingTime = "Open 24 hours",
            safetyInfo = "Can get very cold at night (5-10°C). Bring warm clothing.",
            transportInfo = "Scenic train from Kandy (6 hrs) or Ella (3 hrs). Bus from Kandy available.",
            dressCode = "Warm layers essential, especially in evenings."
        ),
        Place(
            name = "Mirissa Beach",
            description = "Stunning crescent-shaped beach popular for whale watching (Nov-Apr), surfing, and nightlife. One of Sri Lanka's best beach destinations.",
            lat = 5.9485, lng = 80.4528,
            category = "Beach",
            address = "Mirissa, Matara District",
            imageUri = "https://upload.wikimedia.org/wikipedia/commons/thumb/6/60/Mirissa_Beach%2C_Sri_Lanka.jpg/640px-Mirissa_Beach%2C_Sri_Lanka.jpg",
            openingTime = "Open 24 hours",
            closingTime = "Open 24 hours",
            safetyInfo = "Strong currents in some areas. Swim near lifeguard stations. Sun protection essential.",
            transportInfo = "Bus or train from Galle (1 hr). Tuk-tuks available locally.",
            localPhrases = "Muhudu (Sea), Surya (Sun)"
        ),
        Place(
            name = "Dambulla Cave Temple",
            description = "A complex of five caves with over 150 Buddha statues and stunning ceiling paintings dating back to the 1st century BC.",
            lat = 7.8568, lng = 80.6498,
            category = "Temple",
            address = "Dambulla, Matale District",
            imageUri = "https://upload.wikimedia.org/wikipedia/commons/thumb/e/e6/Dambulla_cave_temple_18.jpg/640px-Dambulla_cave_temple_18.jpg",
            openingTime = "7:00 AM",
            closingTime = "7:00 PM",
            dressCode = "Shoulders and knees covered. Remove shoes at the entrance.",
            safetyInfo = "Steep climb of 350+ steps to reach caves. Beware of monkeys.",
            transportInfo = "Bus from Kandy (2 hrs) or Colombo (4.5 hrs). Located along Kandy-Anuradhapura highway."
        ),
        Place(
            name = "Ministry of Crab",
            description = "Celebrity chef Dharshan Munidasa's world-famous restaurant specializing in Sri Lankan crab dishes. Housed in the historic Dutch Hospital.",
            lat = 6.9344, lng = 79.8428,
            category = "Restaurant",
            address = "Old Dutch Hospital, Colombo Fort",
            imageUri = "https://upload.wikimedia.org/wikipedia/commons/thumb/a/a8/Dutch_Hospital_Shopping_Precinct%2C_Colombo.jpg/640px-Dutch_Hospital_Shopping_Precinct%2C_Colombo.jpg",
            openingTime = "12:00 PM",
            closingTime = "10:30 PM",
            safetyInfo = "Reservations essential. Can be busy during weekends.",
            transportInfo = "Walking distance from Colombo Fort Railway Station. Tuk-tuk from anywhere in Colombo.",
            dressCode = "Smart casual. No beachwear."
        ),
        Place(
            name = "Colombo National Museum",
            description = "Sri Lanka's largest museum with exhibits spanning natural history, art, ethnology, and the island's rich cultural heritage since the 4th century BC.",
            lat = 6.9107, lng = 79.8608,
            category = "Museum",
            address = "Ananda Coomaraswamy Mawatha, Colombo 7",
            imageUri = "https://upload.wikimedia.org/wikipedia/commons/thumb/1/1e/Colombo_National_Museum.jpg/640px-Colombo_National_Museum.jpg",
            openingTime = "9:00 AM",
            closingTime = "5:00 PM",
            safetyInfo = "No photography inside galleries. Bags may be checked at entrance.",
            transportInfo = "Bus routes 100, 138 from Colombo Fort. Near Viharamahadevi Park."
        ),
        Place(
            name = "Kandy Central Market",
            description = "Vibrant local market selling fresh produce, spices, handcrafts, and street food. A perfect spot to experience authentic Sri Lankan daily life.",
            lat = 7.2920, lng = 80.6350,
            category = "Shopping",
            address = "Station Road, Kandy",
            imageUri = "https://upload.wikimedia.org/wikipedia/commons/thumb/4/4a/Kandy_central_market.jpg/640px-Kandy_central_market.jpg",
            openingTime = "6:00 AM",
            closingTime = "7:00 PM",
            safetyInfo = "Keep valuables safe in crowded areas. Bargaining is expected.",
            transportInfo = "Adjacent to Kandy Railway Station. Walking distance from Temple of the Tooth.",
            localPhrases = "Kiiyada (How much?), Hari hodai (Very good)"
        ),
        Place(
            name = "Pinnawala Elephant Orphanage",
            description = "Home to the largest herd of captive elephants in the world. Watch elephants bathe in the river — a unique and heartwarming experience.",
            lat = 7.3005, lng = 80.3854,
            category = "Attraction",
            address = "Pinnawala, Kegalle District",
            imageUri = "https://upload.wikimedia.org/wikipedia/commons/thumb/d/da/Pinnawala_Elephant_Orphanage_2012.jpg/640px-Pinnawala_Elephant_Orphanage_2012.jpg",
            openingTime = "8:30 AM",
            closingTime = "6:00 PM",
            safetyInfo = "Don't get too close to elephants. Follow staff instructions during bathing time.",
            transportInfo = "Bus from Kegalle (30 min). Taxi from Kandy (1.5 hrs)."
        ),
    )
}

