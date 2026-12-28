package com.kidzquiz.app.content

/**
 * Spelling words by tier. Words spelled differently in British and American English are left out.
 * Line format: word | clue | misspelling | misspelling | misspelling
 */
object SpellingBank {

    data class Entry(val word: String, val clue: String, val misspellings: List<String>)

    val byTier: Map<Int, List<Entry>> by lazy {
        mapOf(1 to T1, 2 to T2, 3 to T3, 4 to T4, 5 to T5, 6 to T6, 7 to T7, 8 to T8, 9 to T9)
            .mapValues { (_, text) -> text.trim().lines().map(::parse) }
    }

    private fun parse(line: String): Entry {
        val p = line.split("|").map { it.trim() }
        require(p.size == 5 && p.none { it.isEmpty() }) { "Bad spelling line: $line" }
        return Entry(p[0], p[1], p.subList(2, 5))
    }

    private const val T1 = """
cat|A pet that says meow|kat|cet|catt
dog|A pet that barks|dogg|dag|doge
sun|It shines in the sky by day|sunn|san|sen
hen|A farm bird that lays eggs|hin|henn|hean
pig|A pink farm animal that says oink|pigg|peg|pyg
bus|A big vehicle that takes children to school|buss|bas|buz
cup|You drink from it|kup|cupp|cap
bed|You sleep in it|bedd|bad|bead
hat|You wear it on your head|hatt|het|haat
fox|A wild orange animal with a bushy tail|foks|focks|fux
red|The colour of a ripe strawberry|redd|rad|wred
box|You can keep toys in it|boks|bocks|bux
leg|You have two of these to walk on|legg|lag|leag
jam|A sweet spread for bread|jamm|gam|jem
net|Used to catch fish|nett|nat|knet
ten|The number after nine|tenn|tin|tan
map|It shows you where places are|mapp|mep|maap
bat|A flying animal that comes out at night|batt|bet|baat
egg|A chick hatches from it|eg|egge|agg
ant|A tiny insect that works in a team|antt|ent|annt
"""

    private const val T2 = """
fish|It swims and has fins|fesh|fissh|fich
frog|A green animal that jumps and croaks|frogg|frag|forg
milk|A white drink from a cow|milc|melk|millk
ship|A large boat|shipp|shep|chip
tree|It has a trunk, branches and leaves|tre|trea|trey
book|You read it|bok|buk|boook
star|It twinkles in the night sky|starr|ster|sdar
moon|It glows in the sky at night|mon|mune|moun
duck|A bird that says quack|duk|duc|dack
ball|You kick or throw it|bal|bawl|boll
cake|You eat it on your birthday|caek|kake|cack
rain|Water that falls from clouds|rane|rayn|raen
bird|An animal with feathers and wings|berd|burd|brid
lamp|It gives light in a room|lammp|lanp|lemp
hand|It has five fingers|hannd|hend|hande
nest|A bird's home|nesst|nast|nist
king|A man who rules a country and wears a crown|kinng|keng|cing
door|You open it to go into a room|dor|dore|doar
five|The number after four|fiv|fyve|fife
blue|The colour of a clear sky|bloo|bleu|blu
"""

    private const val T3 = """
apple|A crunchy red or green fruit|aple|appel|appul
house|A building where a family lives|hous|howse|huose
water|You drink it when you are thirsty|watter|warter|woter
happy|How you feel when you smile|hapy|happey|happi
green|The colour of grass|gren|grean|greene
bread|Used to make a sandwich|bred|braed|breade
chair|You sit on it|chare|cher|chiar
train|It runs on rails|trane|trayn|trian
smile|What your mouth does when you are happy|smyle|smiel|smille
plant|It grows in soil|plannt|plent|plante
sheep|A farm animal covered in wool|shep|sheap|sheepe
snake|A long animal with no legs|snaek|snack|sneak
beach|A sandy place by the sea|beech|beetch|baech
cloud|A white or dark shape in the sky|clowd|clould|cluod
tiger|A big cat with stripes|tigger|tyger|tigar
seven|The number after six|sevin|sevven|sefen
queen|A woman who rules a country and wears a crown|quean|qween|kween
light|The opposite of dark|lite|lihgt|liet
night|When the sky is dark and we sleep|nite|nihgt|nyght
table|You eat dinner at it|tabel|tabble|taybel
"""

    private const val T4 = """
school|The place where you go to learn|skool|scool|shcool
friend|Someone you like and play with|freind|frend|friende
animal|A lion, a fish or a bird is one|animel|annimal|aminal
orange|A round fruit and also a colour|ornge|orenge|orinje
flower|The colourful part of a plant|flouer|flowwer|flawer
summer|The hottest season|sumer|summar|somer
winter|The coldest season|wintur|wintar|winnter
rabbit|A furry animal with long ears|rabit|rabbet|rabitt
monkey|An animal that swings in trees|munkey|monky|monkie
pencil|You write or draw with it|pensil|pencel|pencill
window|You look through it to see outside|windo|windoe|winndow
yellow|The colour of a banana|yelow|yellowe|yallow
birthday|The day you turn one year older|birthdy|berthday|birfday
garden|A place where flowers and vegetables grow|gardin|gardan|garrden
people|More than one person|peple|poeple|peeple
little|The opposite of big|littel|litle|liddle
mother|A woman who has a child|muther|mothar|mothir
brother|A boy who has the same parents as you|bruther|brothar|brotther
kitchen|The room where food is cooked|kichen|kitchin|citchen
chicken|A farm bird kept for its eggs|chiken|chickin|chikken
"""

    private const val T5 = """
because|A word used to give a reason|becuase|becose|becaus
knife|A sharp tool for cutting|nife|knive|kniffe
knee|The joint in the middle of your leg|nee|kneee|knea
write|To put words on paper|rwite|wright|writte
whale|The largest animal in the sea|wale|whail|wheel
thumb|The short, thick finger on your hand|thum|thumbe|tumb
castle|A strong stone building where a king might live|casle|cassel|castel
island|Land with water all around it|iland|ilsand|islend
climb|To go up a ladder or a tree|clime|climbe|klimb
ghost|A spooky spirit in stories|gost|goast|ghoste
honest|Always telling the truth|onest|honist|honnest
answer|What you give to a question|anser|awnser|answar
Wednesday|The day after Tuesday|Wensday|Wednsday|Wendesday
February|The second month of the year|Febuary|Febrary|Februery
sandwich|A filling between two slices of bread|sandwitch|sanwich|sandwhich
elephant|A huge animal with a trunk|elefant|elephent|eliphant
dolphin|A clever sea animal that leaps out of the water|dolfin|dolphen|dollphin
question|Something you ask|queston|qestion|quesstion
picture|A drawing or a photo|pitcher|pictur|pickture
laugh|What you do when something is funny|laff|lauph|laughe
"""

    private const val T6 = """
beautiful|Very pretty|beutiful|beautifull|butiful
different|Not the same|diffrent|diferent|differant
quiet|Not noisy|quiat|qiuet|quite
tomorrow|The day after today|tommorow|tomorow|tommorrow
surprise|Something you did not expect|suprise|surprize|surprice
library|A place where you can borrow books|libary|librery|liberry
believe|To think that something is true|beleive|belive|beleave
address|It tells the postman where you live|adress|addres|adresse
bicycle|It has two wheels and pedals|bycicle|bicicle|bycycle
calendar|It shows the days and months of the year|calender|calander|callendar
caught|Got hold of a ball that was thrown|cought|caugt|cort
enough|As much as you need|enuff|enouph|enogh
straight|Not bent or curved|strait|straigt|strate
vegetable|A carrot or a potato is one|vegtable|vegetible|vegitable
chocolate|A sweet brown treat made from cocoa|choclate|chocolat|chocalate
dangerous|Not safe|dangerus|dangorous|dangeros
mountain|Very high land with a peak|mountin|mountian|moutain
scissors|A tool for cutting paper|sissors|scissers|scisors
thought|An idea in your mind|thougt|thawt|thougth
breakfast|The first meal of the day|brekfast|breakfest|breckfast
"""

    private const val T7 = """
necessary|Something you must have|neccessary|necesary|neccesary
separate|To keep things apart|seperate|separete|seprate
knowledge|What you gain by learning|knowlege|nowledge|knowledje
temperature|How hot or cold something is|temprature|temperture|tempreture
restaurant|A place where you buy and eat a meal|restaraunt|resturant|restaurent
environment|The natural world around us|enviroment|enviornment|environmant
government|The group of people who run a country|goverment|governmant|govermant
experiment|A test done in science|experament|expirement|experimant
interesting|The opposite of boring|intresting|interisting|intaresting
disappear|To vanish from sight|dissapear|disapear|dissappear
beginning|The very start|begining|beggining|beginnning
business|A shop or company is one|busness|buisness|bussiness
strength|How strong something is|strenth|strengh|stregnth
height|How tall something is|hieght|hight|heigth
weight|How heavy something is|wieght|weigth|waight
lightning|A bright flash in the sky during a storm|lightening|litening|lightnin
dictionary|A book that tells you what words mean|dictionery|dictonary|dicshunary
stomach|The part of your body where food goes|stomache|stumach|stomack
guitar|A musical instrument with six strings|gitar|guiter|geetar
delicious|Very tasty|delishous|delicous|dilicious
"""

    private const val T8 = """
rhythm|The beat in music|rythm|rhythym|rithm
embarrassed|Feeling shy or silly in front of others|embarassed|embarrased|embarased
committee|A group chosen to make decisions|comittee|commitee|committe
occasion|A special event|ocasion|occassion|ocassion
immediately|Right now, without waiting|immediatly|imediately|immedietly
definitely|Without any doubt|definately|definitly|definetly
accommodate|To have enough room for someone|accomodate|acommodate|acomodate
conscience|The inner voice that tells you right from wrong|concience|conscence|consience
receive|To get something that is sent to you|recieve|receve|receeve
mischievous|Naughty in a playful way|mischievious|mischevous|mischeivous
parliament|The group that makes a country's laws|parliment|parlament|parliamant
language|English or Hindi is one|langauge|languge|langwidge
exaggerate|To say something is bigger than it is|exagerate|exaggarate|exxagerate
privilege|A special right or advantage|privelege|priviledge|privlege
queue|A line of people waiting|que|queu|quewe
vehicle|A car, bus or lorry is one|vehical|vehicel|veicle
muscle|It helps your body move|mussel|muscel|musle
ancient|Very, very old|anceint|anchent|ancint
curious|Wanting to know more|curius|curios|courious
success|What you have when you reach your goal|sucess|succes|sucsess
"""

    private const val T9 = """
stationery|Pens, paper and envelopes|stationary|stationry|stationerry
stationary|Standing still, not moving|stationery|stationry|stasionary
principal|The head of a school|principle|princepal|prinsipal
principle|A rule or belief that guides you|principal|prinsiple|princeple
complement|To go well together with something|compliment|complemant|compliement
compliment|A kind thing you say about someone|complement|complimant|complament
their|Belonging to them|there|thier|theyre
weather|Rain, sun or snow|whether|wether|wheather
whether|A word used when choosing between two things|weather|wether|wheather
pneumonia|A serious illness of the lungs|neumonia|pnumonia|pneumonea
chrysanthemum|A garden flower with many petals|crysanthemum|chrysanthamum|chrisanthemum
entrepreneur|A person who starts a business|entreprenur|entrepeneur|enterpreneur
questionnaire|A list of questions to find out what people think|questionaire|questionnare|questionairre
conscientious|Careful to do your work well|consciencious|concientious|conscientous
hippopotamus|A huge African animal that lives in rivers|hippopotomus|hipopotamus|hippapotamus
bureaucracy|A system with many offices and rules|beaurocracy|bureacracy|burocracy
handkerchief|A cloth square for your nose|hankerchief|handkercheif|handkerchif
silhouette|A dark shape seen against the light|silouette|silhouete|sillhouette
lieutenant|An army officer below a captain|leutenant|lieutenent|liutenant
reminiscent|Making you think of something from the past|reminicent|reminiscant|remeniscent
"""
}
