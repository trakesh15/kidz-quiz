package com.kidzquiz.app.content

import com.kidzquiz.app.model.Question
import kotlin.random.Random

/**
 * Geography questions by tier, limited to stable, widely agreed facts.
 * Line format: question | answer | wrong | wrong | wrong | explanation
 */
object GeographyBank {

    data class Entry(val prompt: String, val answer: String, val wrong: List<String>, val explanation: String) {
        fun toQuestion(random: Random) = Question.Choice(prompt, answer, (wrong + answer).shuffled(random), explanation)
    }

    val byTier: Map<Int, List<Entry>> by lazy {
        mapOf(1 to T1, 2 to T2, 3 to T3, 4 to T4, 5 to T5, 6 to T6, 7 to T7, 8 to T8, 9 to T9)
            .mapValues { (_, text) -> text.trim().lines().map(::parse) }
    }

    private fun parse(line: String): Entry {
        val p = line.split("|").map { it.trim() }
        require(p.size == 6 && p.none { it.isEmpty() }) { "Bad geography line: $line" }
        return Entry(p[0], p[1], p.subList(2, 5), p[5])
    }

    // Land, water and simple places
    private const val T1 = """
What do we call the planet we live on?|Earth|Mars|The Moon|The Sun|Our home planet is called Earth.
What shape is the Earth most like?|A ball|A box|A plate|A cone|The Earth is round like a ball.
What do we call a very big area of salty water?|Ocean|Pond|Puddle|Well|Oceans are huge and salty.
What is a piece of land with water all around it?|Island|Mountain|Desert|Valley|An island has water on every side.
What is very high land that rises to a peak?|Mountain|River|Beach|Lake|Mountains are much higher than the land around them.
What do we call a hot, dry, sandy place with very little rain?|Desert|Forest|Swamp|Lake|Deserts get very little rain.
Where do many trees grow close together?|Forest|Desert|Ocean|Beach|A forest is a large area full of trees.
What flows across the land towards the sea?|River|Hill|Road|Cave|Rivers carry water across the land.
What do we use to find places and see where things are?|A map|A clock|A spoon|A ruler|A map is a drawing of a place from above.
What is a round model of the Earth called?|Globe|Kite|Wheel|Balloon|A globe shows the Earth's round shape.
Which of these is the sandy place next to the sea?|Beach|Mountain|Forest|Farm|A beach is where the land meets the sea.
What do we call it when the Sun goes down in the evening?|Sunset|Sunrise|Noon|Midnight|The Sun seems to go down because the Earth turns.
On a map, what is usually coloured blue?|Water|Roads|Houses|Sand|Blue usually shows seas, lakes and rivers.
What is water surrounded by land called?|Lake|Island|Hill|Desert|A lake has land all around it.
Which place has lots of tall buildings and many people?|City|Farm|Desert|Beach|Cities are large and busy.
Where are cows, crops and barns usually found?|Farm|Airport|Ocean|City centre|Farmers grow food and keep animals on farms.
What is frozen water called?|Ice|Steam|Sand|Cloud|Water turns to ice when it gets very cold.
What falls from clouds as drops of water?|Rain|Leaves|Dust|Sand|Rain is water falling from clouds.
What do we cross to get over a river on foot?|A bridge|A tunnel of ice|A ladder|A fence|Bridges let us cross over water.
Which is smaller than a mountain?|A hill|The sky|An ocean|A continent|A hill is high land, but lower than a mountain.
"""

    // Directions, weather and first map skills
    private const val T2 = """
How many main compass directions are there?|4|2|6|10|They are north, south, east and west.
Which direction is opposite north?|South|East|West|Up|North and south are opposites.
Which direction is opposite east?|West|North|South|Down|East and west are opposites.
Where does the Sun rise?|In the east|In the west|In the north|In the south|The Sun rises in the east and sets in the west.
On most maps, which direction is at the top?|North|South|East|West|Most maps put north at the top.
What tool shows which way is north?|Compass|Thermometer|Telescope|Clock|A compass needle points north.
What tells you what the symbols on a map mean?|The key|The title|The border|The fold|The map key, or legend, explains the symbols.
Which place is very cold and covered in ice?|Antarctica|The Sahara|Hawaii|Egypt|Antarctica is almost completely covered in ice.
Which animal lives in Antarctica?|Penguin|Camel|Tiger|Kangaroo|Several kinds of penguin live in Antarctica.
Which animal is well known for living in deserts?|Camel|Penguin|Whale|Seal|Camels can go a long time without drinking.
What is the low land between hills or mountains?|Valley|Peak|Cliff|Island|A valley lies between higher land.
What do we call a mountain that can erupt with lava?|Volcano|Glacier|Canyon|Plain|Volcanoes can throw out lava, ash and gas.
What covers more of the Earth's surface?|Water|Land|Cities|Roads|About 7 tenths of the surface is water.
What is the top of a mountain called?|Peak|Base|Shore|Bank|The highest point is the peak, or summit.
What is the land along the edge of the sea?|Coast|Valley|Desert|Peak|The coast is where land meets the sea.
What do we call water falling over the edge of a cliff?|Waterfall|Lake|Pond|Tide|A river makes a waterfall when it drops over a cliff.
Which season is usually the coldest?|Winter|Summer|Spring|Autumn|Winter is usually the coldest time of year.
If you face north, which direction is on your right?|East|West|South|North|Facing north, east is right and west is left.
If you face north, which direction is behind you?|South|East|West|North|South is opposite north.
What do we call the line where the land seems to meet the sky?|Horizon|Coast|Equator|Border|The horizon is where land or sea seems to touch the sky.
"""

    // Continents and oceans
    private const val T3 = """
How many continents are there, when counted as in most English school books?|7|3|5|10|Africa, Antarctica, Asia, Australia, Europe, North America and South America.
How many oceans are usually named on world maps today?|5|2|8|12|Pacific, Atlantic, Indian, Southern and Arctic.
Which is the largest continent?|Asia|Europe|Africa|Australia|Asia is the largest continent in area and people.
Which is the smallest continent?|Australia|Asia|Africa|Europe|Australia is the smallest of the seven continents.
Which is the largest ocean?|Pacific Ocean|Atlantic Ocean|Indian Ocean|Arctic Ocean|The Pacific is the largest and deepest ocean.
Which is the smallest ocean?|Arctic Ocean|Pacific Ocean|Indian Ocean|Atlantic Ocean|The Arctic Ocean is around the North Pole.
Which continent is the South Pole on?|Antarctica|Africa|Asia|Europe|The South Pole is in Antarctica.
Which ocean surrounds the North Pole?|Arctic Ocean|Indian Ocean|Southern Ocean|Atlantic Ocean|The North Pole lies in the icy Arctic Ocean.
Which continent is Egypt mostly in?|Africa|Europe|South America|Australia|Most of Egypt is in north-east Africa.
Which continent is India in?|Asia|Africa|Europe|North America|India is in the south of Asia.
Which continent is France's mainland in?|Europe|Asia|Africa|South America|Mainland France is in western Europe.
Which continent is Brazil in?|South America|Africa|Europe|Asia|Brazil is the largest country in South America.
Which continent is Canada in?|North America|South America|Europe|Asia|Canada is in the north of North America.
Which ocean lies between Africa and Australia?|Indian Ocean|Atlantic Ocean|Arctic Ocean|Baltic Sea|The Indian Ocean is east of Africa and west of Australia.
Which ocean lies between Europe and North America?|Atlantic Ocean|Indian Ocean|Southern Ocean|Red Sea|Ships cross the Atlantic between Europe and North America.
Which imaginary line runs around the middle of the Earth?|Equator|Horizon|Border|Coastline|The Equator is halfway between the poles.
What are the most northern and southern points on Earth called?|Poles|Peaks|Corners|Coasts|They are the North Pole and the South Pole.
On which continent do wild lions and giraffes roam the savanna?|Africa|Europe|Antarctica|South America|African savannas are home to lions and giraffes.
On which continent do wild kangaroos hop across the land?|Australia|Africa|Europe|South America|Kangaroos live in the wild in Australia.
Which continent has no countries of its own?|Antarctica|Asia|Europe|Africa|Antarctica has research stations but no countries.
"""

    // Countries and landmarks
    private const val T4 = """
In which country is the Eiffel Tower?|France|Italy|Spain|Germany|The Eiffel Tower is in Paris, France.
In which country is the Taj Mahal?|India|China|Japan|Egypt|The Taj Mahal is in Agra, India.
In which country are the Great Pyramids of Giza?|Egypt|Mexico|India|Greece|The pyramids stand near Cairo in Egypt.
In which country is the famous Great Wall, over 20,000 km long in all?|China|Japan|Russia|Thailand|The Great Wall of China was built over many centuries.
In which country is the Colosseum?|Italy|Greece|France|Turkey|The Colosseum is in Rome, Italy.
In which country does Big Ben ring?|United Kingdom|Ireland|Canada|Netherlands|Big Ben is a bell in a clock tower in London.
In which city is the famous Statue of Liberty?|New York City|London|Sydney|Toronto|It stands on an island in New York Harbor.
In which country is the Sydney Opera House?|Australia|New Zealand|United Kingdom|South Africa|Sydney is a city in Australia.
Which country is shaped like a boot?|Italy|Spain|Norway|Chile|Italy looks like a boot on the map.
Which is the largest country in the world by area?|Russia|India|Brazil|Egypt|Russia stretches across Europe and Asia.
Which is the smallest country in the world?|Vatican City|Portugal|Japan|Nepal|Vatican City is inside the city of Rome.
Which country is famous for Mount Fuji?|Japan|China|India|Peru|Mount Fuji is Japan's highest mountain.
Which country has a red maple leaf on its flag?|Canada|Mexico|Norway|Japan|The maple leaf is a symbol of Canada.
Which country lies just south of the United States?|Mexico|Canada|Brazil|Argentina|Mexico shares a long border with the United States.
Which country lies along the northern border of mainland United States?|Canada|Mexico|Greenland|Iceland|Canada is north of the mainland United States.
In which country would you find the ancient city of Machu Picchu?|Peru|Spain|Egypt|India|Machu Picchu is high in the Andes of Peru.
Which country is famous for tulips and windmills?|Netherlands|Egypt|Peru|India|The Netherlands is known for both.
Which country is made up of thousands of islands in East Asia?|Japan|Mongolia|Nepal|Laos|Japan has thousands of islands, with four main large ones.
On which continent is Kenya?|Africa|Asia|Europe|South America|Kenya is in East Africa.
On which continent is Argentina?|South America|Africa|Europe|Asia|Argentina is in the south of South America.
"""

    // Capitals and flags
    private const val T5 = """
What is the capital of France?|Paris|Lyon|Rome|Madrid|Paris is the capital of France.
What is the capital of Japan?|Tokyo|Osaka|Beijing|Seoul|Tokyo is the capital of Japan.
What is the capital of India?|New Delhi|Mumbai|Kolkata|Chennai|New Delhi is the capital of India.
What is the capital of the United Kingdom?|London|Manchester|Dublin|Liverpool|London is the capital of the United Kingdom.
What is the capital of Italy?|Rome|Milan|Venice|Athens|Rome is the capital of Italy.
What is the capital of Spain?|Madrid|Barcelona|Lisbon|Paris|Madrid is in the centre of Spain.
What is the capital of Germany?|Berlin|Munich|Vienna|Hamburg|Berlin is the capital of Germany.
What is the capital of China?|Beijing|Shanghai|Tokyo|Hong Kong|Beijing is the capital of China.
What is the capital of Russia?|Moscow|Saint Petersburg|Kyiv|Warsaw|Moscow is the capital of Russia.
What is the capital of Egypt?|Cairo|Alexandria|Nairobi|Tunis|Cairo is on the River Nile.
What is the capital of the United States?|Washington, D.C.|New York City|Los Angeles|Chicago|The President's home, the White House, is there.
What is the capital of Greece?|Athens|Rome|Istanbul|Sofia|Athens is one of the world's oldest cities.
Which country has this flag? 🇯🇵|Japan|China|South Korea|Bangladesh|Japan's flag is a red circle on white.
Which country has this flag? 🇮🇳|India|Ireland|Italy|Niger|India's flag has a blue wheel in the centre.
Which country has this flag? 🇧🇷|Brazil|Argentina|Portugal|Jamaica|Brazil's flag has a blue globe on a yellow diamond.
Which country has this flag? 🇨🇭|Switzerland|Denmark|England|Austria|Switzerland's flag is a white cross on red.
Which country has this flag? 🇿🇦|South Africa|Kenya|Ghana|Jamaica|South Africa's flag has six colours.
Which country has this flag? 🇰🇷|South Korea|Japan|China|Vietnam|South Korea's flag has a red and blue circle.
Which country has this flag? 🇩🇪|Germany|Belgium|Spain|France|Germany's flag is black, red and gold.
Which country has this flag? 🇫🇷|France|Netherlands|Italy|Russia|France's flag has blue, white and red upright stripes.
"""

    // Trickier capitals, neighbours and landmarks
    private const val T6 = """
What is the capital of Australia?|Canberra|Sydney|Melbourne|Perth|Sydney is bigger, but Canberra is the capital.
What is the capital of Canada?|Ottawa|Toronto|Vancouver|Montreal|Toronto is bigger, but Ottawa is the capital.
What is the capital of Brazil?|Brasília|Rio de Janeiro|São Paulo|Salvador|Brasília was specially built and became the capital in 1960.
What is the capital of New Zealand?|Wellington|Auckland|Christchurch|Canberra|Wellington is on the North Island.
What is the capital of Turkey?|Ankara|Istanbul|Izmir|Athens|Istanbul is bigger, but Ankara is the capital.
What is the capital of Kenya?|Nairobi|Mombasa|Kampala|Cairo|Nairobi is the capital of Kenya.
What is the capital of Argentina?|Buenos Aires|Santiago|Lima|Montevideo|Buenos Aires is on the coast of Argentina.
What is the capital of Thailand?|Bangkok|Hanoi|Manila|Phuket|Bangkok is the capital of Thailand.
What is the capital of Portugal?|Lisbon|Porto|Madrid|Seville|Lisbon is on the Atlantic coast.
What is the capital of Nepal?|Kathmandu|New Delhi|Dhaka|Pokhara|Kathmandu is in a valley in the Himalayas.
In which country is the ancient rock city of Petra?|Jordan|Egypt|Iraq|Greece|Petra is carved into pink rock in Jordan.
In which country is the temple of Angkor Wat?|Cambodia|Thailand|Vietnam|India|Angkor Wat is on Cambodia's flag.
In which city does the Christ the Redeemer statue stand?|Rio de Janeiro|Lisbon|Buenos Aires|Lima|It looks over Rio de Janeiro in Brazil.
In which country is the Leaning Tower of Pisa?|Italy|Spain|France|Greece|Pisa is a city in Italy.
Which two continents does Turkey lie in?|Europe and Asia|Africa and Asia|Europe and Africa|Asia and Australia|The city of Istanbul is in both continents.
Which country is completely surrounded by South Africa?|Lesotho|Kenya|Ghana|Namibia|Lesotho is a mountain country inside South Africa.
What do we call a country with no sea coast?|Landlocked|Tropical|Coastal|Polar|Nepal and Mongolia are both landlocked.
Which of these countries is landlocked?|Mongolia|Japan|Brazil|Australia|Mongolia lies between Russia and China.
Which country has this flag? 🇳🇵|Nepal|Bhutan|India|Switzerland|Nepal's flag is the only national flag without four sides.
Which country has this flag? 🇬🇷|Greece|Finland|Argentina|Israel|Greece's flag has blue and white stripes and a cross.
"""

    // Rivers, mountains and deserts
    private const val T7 = """
What is the highest mountain above sea level?|Mount Everest|K2|Kilimanjaro|Mont Blanc|Everest is about 8,849 metres high.
Mount Everest is on the border of China and which country?|Nepal|India|Japan|Pakistan|Everest is in the Himalayas, between Nepal and China.
Which river flows through Egypt?|Nile|Amazon|Ganges|Danube|Ancient Egypt grew up beside the Nile.
Which river carries the most water in the world?|Amazon|Nile|Thames|Rhine|The Amazon carries far more water than any other river.
What is the largest hot desert in the world?|Sahara|Gobi|Kalahari|Atacama|The Sahara covers much of North Africa.
Which mountains run along the west side of South America?|Andes|Alps|Himalayas|Rockies|The Andes are the longest mountain range on land.
Which mountains run through Switzerland, Austria and northern Italy?|Alps|Andes|Himalayas|Rockies|The Alps are in Europe.
What is the highest mountain in Africa?|Kilimanjaro|Mount Everest|Mont Blanc|Mount Fuji|Kilimanjaro is in Tanzania.
Which river flows through London?|Thames|Seine|Rhine|Danube|The Thames flows through London to the North Sea.
Which river flows through Paris?|Seine|Thames|Danube|Nile|The Seine flows past the Eiffel Tower.
Which desert is in Mongolia and northern China?|Gobi|Sahara|Kalahari|Mojave|The Gobi can be very cold in winter.
Which large rainforest is mostly in Brazil?|Amazon|Congo|Black Forest|Daintree|The Amazon is the world's largest rainforest.
In which country are most of the wide plains called the Outback?|Australia|Kenya|Canada|Spain|The Outback is the dry inland part of Australia.
What is the place where a river begins called?|Source|Mouth|Bank|Delta|Rivers start at the source and end at the mouth.
What is the place where a river meets the sea called?|Mouth|Source|Peak|Dam|A river ends at its mouth.
What is a smaller river that joins a bigger one?|Tributary|Canal|Lagoon|Glacier|Tributaries add water to larger rivers.
What is a large, slow-moving mass of ice on land?|Glacier|Iceberg|Volcano|Geyser|Glaciers slowly slide downhill.
Which river flows through the Grand Canyon?|Colorado|Mississippi|Amazon|Hudson|The Colorado River helped carve the canyon.
Which sea separates southern Europe from North Africa?|Mediterranean Sea|Baltic Sea|Caribbean Sea|Coral Sea|The Mediterranean lies between the two.
What is the world's largest island that is not a continent?|Greenland|Madagascar|Iceland|Great Britain|Greenland is mostly covered in ice.
"""

    // Climate, globe lines and map skills
    private const val T8 = """
What is the average weather of a place over many years called?|Climate|Season|Forecast|Storm|Weather changes daily; climate is the long-term pattern.
What are the lines that run east to west around a globe called?|Lines of latitude|Lines of longitude|Contour lines|Borders|Latitude tells how far north or south you are.
What are the lines that run from pole to pole called?|Lines of longitude|Lines of latitude|Contour lines|Coastlines|Longitude tells how far east or west you are.
What is the latitude of the Equator?|0 degrees|45 degrees|90 degrees|180 degrees|Latitude is measured north and south from the Equator.
What is the 0 degree line of longitude called?|Prime Meridian|Equator|Tropic of Cancer|Arctic Circle|The Prime Meridian passes through Greenwich, London.
What does the scale on a map tell you?|How distances compare to real life|Which way is north|What the weather is like|How many people live there|A scale might show that 1 cm stands for 1 km.
On a map, 1 cm stands for 5 km. How far is 4 cm?|20 km|9 km|5 km|45 km|4 × 5 = 20, so it is 20 km.
On a map, 1 cm stands for 10 km. How many cm show 30 km?|3 cm|30 cm|10 cm|300 cm|30 ÷ 10 = 3, so it is 3 cm.
Which direction is halfway between north and east?|North-east|North-west|South-east|South-west|North-east is between north and east.
Which direction is halfway between south and west?|South-west|South-east|North-west|North-east|South-west is between south and west.
Which climate is hot and wet all year?|Tropical rainforest|Polar|Desert|Mountain|Rainforests grow near the Equator.
What usually happens to temperature as you climb a mountain?|It gets colder|It gets hotter|It stays the same|It changes to night|Higher places are usually colder.
Why do we have day and night?|The Earth spins|The Sun goes around us|Clouds cover the Sun|The Moon blocks the Sun|The Earth spins once about every 24 hours.
What causes the seasons?|The Earth's tilt as it goes round the Sun|The Moon's shape|The speed of the wind|The size of the oceans|The tilt gives places more or less sunlight through the year.
When it is summer in the UK, what season is it in Australia?|Winter|Summer|Spring|Autumn|The two halves of the Earth have opposite seasons.
What are the lines joining places of equal height on a map?|Contour lines|Lines of longitude|Borders|Grid squares|Close contour lines mean steep land.
On a map, what do contour lines very close together show?|Steep land|Flat land|Deep water|A busy road|The height changes quickly where lines are close.
Which half of the Earth is north of the Equator?|Northern Hemisphere|Southern Hemisphere|Western Hemisphere|Arctic Circle|Hemisphere means half of a sphere.
What is the seasonal wind that brings heavy rain to South Asia?|Monsoon|Tornado|Blizzard|Breeze|Farmers in South Asia rely on monsoon rain.
What is the cold, treeless land of the far north called?|Tundra|Savanna|Rainforest|Prairie|The ground below the tundra stays frozen.
"""

    // Challenging world knowledge
    private const val T9 = """
What is the deepest known part of the ocean called?|Mariana Trench|Grand Canyon|Great Rift Valley|Bermuda Triangle|It is in the western Pacific Ocean.
Which canal joins the Mediterranean Sea and the Red Sea?|Suez Canal|Panama Canal|Erie Canal|Kiel Canal|The Suez Canal is in Egypt.
Which canal joins the Atlantic and Pacific Oceans?|Panama Canal|Suez Canal|Grand Canal|Kiel Canal|It saves ships from sailing around South America.
Which strait separates Spain and Morocco?|Strait of Gibraltar|Bering Strait|Cook Strait|Strait of Malacca|It joins the Atlantic to the Mediterranean.
Which strait separates Asia and North America?|Bering Strait|Strait of Gibraltar|Cook Strait|Bass Strait|It lies between Russia and Alaska.
What is the largest coral reef system in the world?|Great Barrier Reef|Red Sea Reef|Belize Barrier Reef|Florida Reef|It is off the north-east coast of Australia.
What is the deepest lake in the world?|Lake Baikal|Lake Victoria|Lake Superior|Lake Geneva|Lake Baikal is in Siberia, Russia.
What is the largest lake in Africa by area?|Lake Victoria|Lake Baikal|Lake Superior|Lake Titicaca|Kenya, Uganda and Tanzania share it.
Which scale can be used to compare the strength of earthquakes?|Richter scale|Celsius scale|Beaufort scale|Map scale|Scientists now mostly use the moment magnitude scale.
What are the huge pieces that make up the Earth's outer shell?|Tectonic plates|Glaciers|Ice caps|Sand dunes|Moving plates cause earthquakes and build mountains.
What is the area with many volcanoes around the Pacific called?|Ring of Fire|Circle of Ash|Belt of Smoke|Line of Lava|Most of the world's earthquakes happen there.
What is flat land made where a river drops mud at its mouth?|Delta|Canyon|Plateau|Glacier|The Nile and Ganges have large deltas.
What is high, mostly flat land called?|Plateau|Valley|Delta|Beach|The Tibetan Plateau is the largest and highest.
What is a narrow strip of land joining two larger areas called?|Isthmus|Strait|Bay|Delta|Panama is on an isthmus.
What is land with water on most sides, joined to the mainland?|Peninsula|Island|Plateau|Valley|Spain and Portugal are on a peninsula.
What is a group of islands called?|Archipelago|Peninsula|Plateau|Canyon|Indonesia is a very large archipelago.
Which desert in Chile is one of the driest places on Earth?|Atacama|Sahara|Gobi|Kalahari|Some parts get almost no rain at all.
What is the capital of Iceland?|Reykjavik|Oslo|Helsinki|Copenhagen|It is the most northern capital of any independent country.
What is the capital of South Korea?|Seoul|Busan|Tokyo|Pyongyang|Pyongyang is the capital of North Korea.
What is the process of land being worn away by wind, water or ice?|Erosion|Evaporation|Eruption|Migration|Erosion can carve cliffs, caves and valleys.
"""
}
