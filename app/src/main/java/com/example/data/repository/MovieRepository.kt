package com.example.data.repository

import android.content.Context
import android.content.SharedPreferences
import com.example.data.model.EraFilter
import com.example.data.model.LanguageFilter
import com.example.data.model.Movie
import com.example.data.model.MovieEra
import com.example.data.model.MovieLanguage
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory

class MovieRepository(context: Context? = null) {

    private val prefs: SharedPreferences? = context?.getSharedPreferences("cinema_imposter_prefs", Context.MODE_PRIVATE)
    private val moshi = Moshi.Builder().addLast(KotlinJsonAdapterFactory()).build()

    private val customMovies = mutableListOf<Movie>()

    init {
        loadCustomMovies()
    }

    private fun loadCustomMovies() {
        prefs?.getString("custom_movies_json", null)?.let { json ->
            try {
                val type = Types.newParameterizedType(List::class.java, Movie::class.java)
                val adapter = moshi.adapter<List<Movie>>(type)
                adapter.fromJson(json)?.let { list ->
                    customMovies.clear()
                    customMovies.addAll(list)
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun saveCustomMovie(movie: Movie) {
        customMovies.add(movie.copy(isCustom = true))
        persistCustomMovies()
    }

    fun deleteCustomMovie(id: String) {
        customMovies.removeAll { it.id == id }
        persistCustomMovies()
    }

    private fun persistCustomMovies() {
        prefs?.let {
            try {
                val type = Types.newParameterizedType(List::class.java, Movie::class.java)
                val adapter = moshi.adapter<List<Movie>>(type)
                val json = adapter.toJson(customMovies)
                it.edit().putString("custom_movies_json", json).apply()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun getAllMovies(): List<Movie> = defaultMovies + customMovies

    fun getFilteredMovies(
        languageFilter: LanguageFilter,
        eraFilter: EraFilter,
        genreFilter: String = "All",
        usedMovieIds: Set<String> = emptySet()
    ): List<Movie> {
        val pool = getAllMovies().filter { movie ->
            // Language match
            val langMatch = when (languageFilter) {
                LanguageFilter.BOTH -> true
                LanguageFilter.MALAYALAM_ONLY -> movie.language == MovieLanguage.MALAYALAM
                LanguageFilter.TAMIL_ONLY -> movie.language == MovieLanguage.TAMIL
            }

            // Era match
            val eraMatch = when (eraFilter) {
                EraFilter.ANY -> true
                EraFilter.CLASSIC -> movie.era == MovieEra.CLASSIC
                EraFilter.RECENT -> movie.era == MovieEra.RECENT
            }

            // Genre match
            val genreMatch = if (genreFilter == "All") true else movie.genre.contains(genreFilter, ignoreCase = true)

            langMatch && eraMatch && genreMatch
        }

        // Filter out recently used movies if pool is large enough
        val unused = pool.filterNot { usedMovieIds.contains(it.id) }
        return if (unused.size >= 5) unused else pool
    }

    companion object {
        // 200+ Curated Malayalam and Tamil Movies
        val defaultMovies: List<Movie> = listOf(
            // --- MALAYALAM RECENT HITS (2010+) ---
            Movie("m001", "Drishyam", MovieLanguage.MALAYALAM, 2013, "Crime / Thriller", "Mohanlal, Meena", "Jeethu Joseph", listOf("Cable TV operator", "August 2nd and 3rd", "Police station construction site", "Family alibi")),
            Movie("m002", "Lucifer", MovieLanguage.MALAYALAM, 2019, "Action / Political", "Mohanlal, Vivek Oberoi, Prithviraj", "Prithviraj Sukumaran", listOf("Stephen Nedumpally", "IUDR political party", "Khureshi Ab'raam", "L2 Empuraan")),
            Movie("m003", "Aavesham", MovieLanguage.MALAYALAM, 2024, "Action / Comedy", "Fahadh Faasil, Hipzster", "Jithu Madhavan", listOf("Ranga Anna", "Re-anga!", "Bangalore college students", "Amban sidekick")),
            Movie("m004", "Premalu", MovieLanguage.MALAYALAM, 2024, "Romance / Comedy", "Naslen, Mamitha Baiju", "Girish A.D.", listOf("Hyderabad IT company", "Sachin & Reenu", "Wanderlust bio guy", "Just friends")),
            Movie("m005", "Manjummel Boys", MovieLanguage.MALAYALAM, 2024, "Survival / Thriller", "Soubin Shahir, Sreenath Bhasi", "Chidambaram", listOf("Guna Caves", "Kodaikanal trip", "Devil's Kitchen", "Kanmani Anbodu song")),
            Movie("m006", "Kumbalangi Nights", MovieLanguage.MALAYALAM, 2019, "Drama / Family", "Fahadh Faasil, Soubin, Shane Nigam", "Madhu C. Narayanan", listOf("Shammi complete man", "Four brothers house", "Tourist island", "Psychopath brother-in-law")),
            Movie("m007", "Bangalore Days", MovieLanguage.MALAYALAM, 2014, "Romance / Drama", "Dulquer, Nivin, Nazriya, Fahadh", "Anjali Menon", listOf("Three cousins", "Dirt bike racing", "RJ Sarah", "Bangalore city life")),
            Movie("m008", "Premam", MovieLanguage.MALAYALAM, 2015, "Romance / Drama", "Nivin Pauly, Sai Pallavi, Anupama", "Alphonse Puthren", listOf("Three stages of love", "Malar Miss", "Butterfly scene", "Red velvet cake")),
            Movie("m009", "Minnal Murali", MovieLanguage.MALAYALAM, 2021, "Superhero / Action", "Tovino Thomas, Guru Somasundaram", "Basil Joseph", listOf("Kurukkanmoola village", "Lightning strike", "Jaison tailor", "Shibu antagonist")),
            Movie("m010", "Bheeshma Parvam", MovieLanguage.MALAYALAM, 2022, "Action / Crime", "Mammootty, Soubin, Shine Tom", "Amal Neerad", listOf("Michaelppa", "Anjootti family", "Chacko & Peter", "1980s Mattancherry")),
            Movie("m011", "Kishkindha Kaandam", MovieLanguage.MALAYALAM, 2024, "Mystery / Drama", "Asif Ali, Vijayaraghavan", "Dinjith Ayyathan", listOf("Monkeys in forest", "Missing gun", "Ex-military father", "Memory loss")),
            Movie("m012", "Brahmayugam", MovieLanguage.MALAYALAM, 2024, "Horror / Period", "Mammootty, Arjun Ashokan", "Rahul Sadasivan", listOf("Black & white film", "Kodumon Potti", "Chathan folklore", "Mana mansion")),
            Movie("m013", "Romancham", MovieLanguage.MALAYALAM, 2023, "Comedy / Horror", "Soubin Shahir, Arjun Ashokan", "Jithu Madhavan", listOf("Ouija board game", "Anamika spirit", "Seven bachelors room", "Bangalore 2007")),
            Movie("m014", "Jaya Jaya Jaya Jaya Hey", MovieLanguage.MALAYALAM, 2022, "Comedy / Drama", "Darshana Rajendran, Basil Joseph", "Vipin Das", listOf("Karate kicks", "Poultry farm business", "Domestic fight", "Courtcase divorce")),
            Movie("m015", "Thallumaala", MovieLanguage.MALAYALAM, 2022, "Action / Comedy", "Tovino Thomas, Kalyani Priyadarshan", "Khalid Rahman", listOf("Non-stop fights", "Wazim & Beepathu", "Theatre fight", "Vlogger wedding")),
            Movie("m016", "Maheshinte Prathikaram", MovieLanguage.MALAYALAM, 2016, "Comedy / Drama", "Fahadh Faasil, Aparna Balamurali", "Dileesh Pothan", listOf("Idukki studio photographer", "Chappal oath", "Jimson fight", "Crispin sidekick")),
            Movie("m017", "Great Indian Kitchen", MovieLanguage.MALAYALAM, 2021, "Drama / Social", "Nimisha Sajayan, Suraj Venjaramoodu", "Jeo Baby", listOf("Dirty dishes", "Tradition vs women freedom", "Sabari season", "Kitchen waste tap")),
            Movie("m018", "Joji", MovieLanguage.MALAYALAM, 2021, "Crime / Drama", "Fahadh Faasil, Baburaj", "Dileesh Pothan", listOf("Macbeth adaptation", "Rich patriarch father", "Air gun purchase", "Pond accident murder")),
            Movie("m019", "Ayyappanum Koshiyum", MovieLanguage.MALAYALAM, 2020, "Action / Drama", "Biju Menon, Prithviraj", "Sachy", listOf("Attappadi police station", "Ex-havildar vs SI Ayyappan", "Ego clash", "Kalakkatha song")),
            Movie("m020", "Virus", MovieLanguage.MALAYALAM, 2019, "Medical / Thriller", "Kunchacko Boban, Parvathy, Tovino", "Aashiq Abu", listOf("Nipah outbreak", "Kozhikode medical college", "Contact tracing", "Fruit bats")),
            Movie("m021", "Joseph", MovieLanguage.MALAYALAM, 2018, "Crime / Mystery", "Joju George, Dileesh Pothan", "M. Padmakumar", listOf("Retired police officer", "Organ harvest scam", "Accident investigation", "Graveyard scene")),
            Movie("m022", "Take Off", MovieLanguage.MALAYALAM, 2017, "Survival / Drama", "Parvathy, Kunchacko Boban, Fahadh", "Mahesh Narayanan", listOf("Nurses trapped in Iraq", "Tikrit hospital", "Indian embassy rescue", "Sameera nurse")),
            Movie("m023", "Trance", MovieLanguage.MALAYALAM, 2020, "Drama / Psychological", "Fahadh Faasil, Nazriya Nazim", "Anwar Rasheed", listOf("Viju Pastor", "Motivational speaker", "Miracle healing business", "Amsterdam high")),
            Movie("m024", "Sudani from Nigeria", MovieLanguage.MALAYALAM, 2018, "Sports / Drama", "Soubin Shahir, Samuel Abiola Robinson", "Zakariya Mohammed", listOf("Sevens football Malappuram", "Foreign player injury", "Umma affection", "Home hospital care")),
            Movie("m025", "Urumi", MovieLanguage.MALAYALAM, 2011, "Historical / Action", "Prithviraj, Prabhu Deva, Genelia", "Santhosh Sivan", listOf("Vasco da Gama assassination", "Flexible blade sword", "Arakkal Kettu", "Aaro Nee Aaro song")),
            Movie("m026", "Charlie", MovieLanguage.MALAYALAM, 2015, "Romance / Drama", "Dulquer Salmaan, Parvathy", "Martin Prakkat", listOf("Free-spirited nomad", "Comic strip mystery", "Kochi graphic art", "Tessa searching")),
            Movie("m027", "Traffic", MovieLanguage.MALAYALAM, 2011, "Thriller / Drama", "Sreenivasan, Kunchacko Boban, Anoop", "Rajesh Pillai", listOf("Heart transport in 150 mins", "Kochi to Palakkad", "Traffic constable Sudevan", "Multi-linear story")),
            Movie("m028", "Ustad Hotel", MovieLanguage.MALAYALAM, 2012, "Drama / Culinary", "Dulquer Salmaan, Thilakan", "Anjali Menon", listOf("Feyrouz biryani", "Kareemikka beach hotel", "Kozhikode beach", "Chef Feyzee")),
            Movie("m029", "Drishyam 2", MovieLanguage.MALAYALAM, 2021, "Crime / Mystery", "Mohanlal, Meena", "Jeethu Joseph", listOf("6 years later", "Film producer dream", "Skeletons exhumed", "Courtroom twist")),
            Movie("m030", "Kattamuthu / Aadujeevitham", MovieLanguage.MALAYALAM, 2024, "Survival / Drama", "Prithviraj Sukumaran", "Blessy", listOf("Najeeb desert survival", "Saudi goat farm", "Benyamin novel", "Masara ordeal")),

            // --- MALAYALAM CLASSICS (Pre-2010) ---
            Movie("m031", "Manichitrathazhu", MovieLanguage.MALAYALAM, 1993, "Horror / Psychological", "Mohanlal, Shobana, Suresh Gopi", "Fazil", listOf("Nagavalli spirit", "Dr. Sunny Joseph", "Madampalli tharavadu", "Oru Murai Vanthu Parthaya")),
            Movie("m032", "Spadikam", MovieLanguage.MALAYALAM, 1995, "Action / Drama", "Mohanlal, Thilakan", "Bhadran", listOf("Aadu Thoma", "Rayban glass", "Lorry driver", "Geometrician Chacko Master")),
            Movie("m033", "Devasuram", MovieLanguage.MALAYALAM, 1993, "Action / Drama", "Mohanlal, Revathi, Napolean", "I.V. Sasi", listOf("Mangalassery Neelakandan", "Mundackal Shekharan", "Bhanumathi dance", "Kalloor Kovilakam")),
            Movie("m034", "Godfather", MovieLanguage.MALAYALAM, 1991, "Comedy / Drama", "N N Pillai, Mukesh, Kanaka", "Siddique-Lal", listOf("Anjooran house", "No women allowed", "Anappara Achamma", "Ramabhadran & Malu")),
            Movie("m035", "Kilukkam", MovieLanguage.MALAYALAM, 1991, "Comedy / Romance", "Mohanlal, Jagathy, Revathi", "Priyadarshan", listOf("Nandini mental illness trick", "Joji tourist guide", "Nischal photographer", "Ooty setting")),
            Movie("m036", "Nadodikkattu", MovieLanguage.MALAYALAM, 1987, "Comedy", "Mohanlal, Sreenivasan", "Sathyan Anthikad", listOf("Dasan & Vijayan", "Dubai ship fraud", "Madras dropoff", "Ananthan Nambiar & Pavanayi")),
            Movie("m037", "In Harihar Nagar", MovieLanguage.MALAYALAM, 1990, "Comedy / Mystery", "Mukesh, Siddique, Jagadish, Ashokan", "Siddique-Lal", listOf("Mahadevan, Govindan, Appukuttan, Thomaskutty", "Maya neighbour", "Honai villain", "Thomaskutty vitto!")),
            Movie("m038", "Sandhesam", MovieLanguage.MALAYALAM, 1991, "Political / Comedy", "Thilakan, Jayaram, Sreenivasan", "Sathyan Anthikad", listOf("RLP vs RSP party", "Polandine patti oru aksharam mindaruthu", "Brothers fight", "Raghavan Nair retired officer")),
            Movie("m039", "Yodha", MovieLanguage.MALAYALAM, 1992, "Action / Fantasy", "Mohanlal, Jagathy, Siddhartha", "Sangeeth Sivan", listOf("Unnikuttan & Appukuttan", "Rimpoche boy", "Nepal monk magic", "Ashokante chinkari")),
            Movie("m040", "Chandralekha", MovieLanguage.MALAYALAM, 1997, "Comedy / Romance", "Mohanlal, Sukanya, Pooja Batra", "Priyadarshan", listOf("Coma patient identity swap", "Appukuttan loan debt", "Alfonsa & Chandra", "Hospital comedy")),
            Movie("m041", "Rajavinte Makan", MovieLanguage.MALAYALAM, 1986, "Crime / Action", "Mohanlal, Ratheesh, Ambika", "Joshiy", listOf("Vincent Gomez", "My phone is my weapon", "Underworld don", "Nancy lawyer")),
            Movie("m042", "CBI Diary Kurippu", MovieLanguage.MALAYALAM, 1988, "Crime / Mystery", "Mammootty, Jagathy, Suresh Gopi", "K. Madhu", listOf("Sethurama Iyer CBI", "Dummy experiment", "Ousephachan police", "Iconic theme music")),
            Movie("m043", "Classmates", MovieLanguage.MALAYALAM, 2006, "Mystery / Romance", "Prithviraj, Jayasurya, Indrajith, Kavya", "Lal Jose", listOf("CMS College 1992 batch", "Reunion party poisoning", "Sukumar & Tara", "Ente Khalbile song")),
            Movie("m044", "Meesa Madhavan", MovieLanguage.MALAYALAM, 2002, "Comedy / Action", "Dileep, Kavya Madhavan, Jagathy", "Lal Jose", listOf("Thiruttu Madhavan", "Pattalam Purushu", "Bhageerathan Pillai", "Ezhupunna castle theft")),
            Movie("m045", "Thenmavin Kombath", MovieLanguage.MALAYALAM, 1994, "Comedy / Romance", "Mohanlal, Shobana, Nedumudi Venu", "Priyadarshan", listOf("Manikkan & Kartumbi", "Sreekrishnan landlord", "Forest cave trap", "Sunderiyey song")),
            Movie("m046", "Ravanaprabhu", MovieLanguage.MALAYALAM, 2001, "Action / Drama", "Mohanlal, Vasundhara Das", "Ranjith", listOf("Mundackal Shekharan revenge", "Savan Savari song", "Kartikeyan son of Neelakandan", "Mangalassery estate")),
            Movie("m047", "Narasimham", MovieLanguage.MALAYALAM, 2000, "Action / Drama", "Mohanlal, Mammootty (cameo)", "Shaji Kailas", listOf("Poovalli Induchoodan", "Nandagopal advocate", "Thilakan father", "Nee po mone Dinesha")),
            Movie("m048", "Kalyanaraman", MovieLanguage.MALAYALAM, 2002, "Comedy / Romance", "Dileep, Navya Nair, Innocent", "Shafi", listOf("Pyari catering service", "Gauri & Raman", "Achuthankutty ghost story", "Ponnum poovum song")),
            Movie("m049", "Punjabi House", MovieLanguage.MALAYALAM, 1998, "Comedy / Romance", "Dileep, Harisree Ashokan, Mohini", "Rafi Mecartin", listOf("Unni mute act", "Ramanan boat worker", "Muthalali boat", "Punjabi wedding house")),
            Movie("m050", "Boeing Boeing", MovieLanguage.MALAYALAM, 1985, "Comedy", "Mohanlal, Mukesh, Jagathy", "Priyadarshan", listOf("Three air hostess girlfriends", "Shyam bachelor flat", "Kuttappan cook", "Schedule timing mixup")),

            // --- TAMIL RECENT HITS (2010+) ---
            Movie("t001", "Vikram", MovieLanguage.TAMIL, 2022, "Action / Thriller", "Kamal Haasan, Vijay Sethupathi, Fahadh", "Lokesh Kanagaraj", listOf("Agent Vikram", "Rolex entry", "Sandhanam drug cartel", "Black Ops masked squad")),
            Movie("t002", "Jailer", MovieLanguage.TAMIL, 2023, "Action / Comedy", "Rajinikanth, Mohanlal, Shiva Rajkumar", "Nelson Dilipkumar", listOf("Muthuvel Pandian", "Hukum song", "Tiger Muthuvel", "Crown theft plot")),
            Movie("t003", "Leo", MovieLanguage.TAMIL, 2023, "Action / Thriller", "Vijay, Trisha, Sanjay Dutt", "Lokesh Kanagaraj", listOf("Parthiban cafe owner", "Himachal hyena attack", "Das & Co tobacco factory", "Bloody Sweet")),
            Movie("t004", "Master", MovieLanguage.TAMIL, 2021, "Action / Drama", "Vijay, Vijay Sethupathi, Malavika", "Lokesh Kanagaraj", listOf("JD alcoholic professor", "Bhavani juvenile don", "Kabaddi match", "Vaathi Coming song")),
            Movie("t005", "96", MovieLanguage.TAMIL, 2018, "Romance / Drama", "Vijay Sethupathi, Trisha", "C. Prem Kumar", listOf("Ram & Janu", "High school reunion", "Yellow saree", "The Life of Ram song")),
            Movie("t006", "Super Deluxe", MovieLanguage.TAMIL, 2019, "Drama / Mystery", "Vijay Sethupathi, Fahadh, Samantha", "Thiagarajan Kumararaja", listOf("Shilpa transgender father", "Dead body hide in sofa", "Alien story", "Four intersecting tales")),
            Movie("t007", "Soorarai Pottru", MovieLanguage.TAMIL, 2020, "Drama / Biopic", "Suriya, Aparna Balamurali", "Sudha Kongara", listOf("Maara low cost airline", "Simply Fly Air Deccan", "Paom maara song", "Rupee 1 flight ticket")),
            Movie("t008", "Kaithi", MovieLanguage.TAMIL, 2019, "Action / Thriller", "Karthi, Narain", "Lokesh Kanagaraj", listOf("Dilli ex-convict", "Biryani eating scene", "Lorry ride overnight", "Dope seizure police station")),
            Movie("t009", "Vada Chennai", MovieLanguage.TAMIL, 2018, "Crime / Drama", "Dhanush, Ameer, Andrea, Samuthirakani", "Vetrimaaran", listOf("Anbu carrom player", "North Chennai carrom tournament", "Rajan leader death", "Prison feud")),
            Movie("t010", "Pariyerum Perumal", MovieLanguage.TAMIL, 2018, "Drama / Social", "Kathir, Anandhi, Yogi Babu", "Mari Selvaraj", listOf("Law college student", "Karuppi dog", "Casteless love", "Principal guidance")),
            Movie("t011", "Asuran", MovieLanguage.TAMIL, 2019, "Action / Drama", "Dhanush, Manju Warrier", "Vetrimaaran", listOf("Sivasami father", "Spear fight", "Land grab dispute", "Upper caste oppression")),
            Movie("t012", "Vikram Vedha", MovieLanguage.TAMIL, 2017, "Crime / Action", "R. Madhavan, Vijay Sethupathi", "Pushkar-Gayathri", listOf("Vikram Encounter cop", "Vedha don stories", "Vikramaditya-Vetala riddle", "Tasak tasak song")),
            Movie("t013", "Doctor", MovieLanguage.TAMIL, 2021, "Action / Comedy", "Sivakarthikeyan, Priyanka Mohan", "Nelson Dilipkumar", listOf("Dr. Varun army doctor", "Human trafficking rescue", "Metro train fight", "Terry & Twin comedy")),
            Movie("t014", "Jai Bhim", MovieLanguage.TAMIL, 2021, "Legal / Drama", "Suriya, Lijomol Jose, Manikandan", "T.J. Gnanavel", listOf("Advocate Chandru", "Irular tribe oppression", "Habeas Corpus petition", "Lockup torture truth")),
            Movie("t015", "Jigarthanda", MovieLanguage.TAMIL, 2014, "Comedy / Crime", "Siddharth, Bobby Simha", "Karthik Subbaraj", listOf("Assault Sethu madurai don", "Karthik film director", "Method acting class", "Sethu comedy transformation")),
            Movie("t016", "Mankatha", MovieLanguage.TAMIL, 2011, "Action / Crime", "Ajith Kumar, Arjun Sarja", "Venkat Prabhu", listOf("Vinayak Mahadevan suspended cop", "500 crore IPL betting theft", "Money heist team", "Strictly no rules")),
            Movie("t017", "Thani Oruvan", MovieLanguage.TAMIL, 2015, "Action / Thriller", "Jayam Ravi, Arvind Swamy, Nayanthara", "M. Raja", listOf("Mithran IPS", "Siddharth Abhimanyu scientist villain", "Bugging device trick", "Organized medical mafia")),
            Movie("t018", "Ratsasan", MovieLanguage.TAMIL, 2018, "Crime / Mystery", "Vishnu Vishal, Amala Paul", "Ram Kumar", listOf("Arun aspiring film director turned cop", "Psycho killer Christopher", "Gift box with doll head", "High school girls target")),
            Movie("t019", "Theri", MovieLanguage.TAMIL, 2016, "Action / Drama", "Vijay, Samantha, Amy Jackson", "Atlee", listOf("Vijay Kumar IPS / Joseph Kuruvilla", "Nivi daughter", "Kerala bakery hideout", "Eena Meena Teeka")),
            Movie("t020", "Mersal", MovieLanguage.TAMIL, 2017, "Action / Drama", "Vijay, Kajal, Samantha, Nithya Menen", "Atlee", listOf("Triple role Vijay", "5 rupee doctor Vetri", "Magician Vetrimaaran", "Aalaporaan Thamizhan song")),
            Movie("t021", "Petta", MovieLanguage.TAMIL, 2019, "Action / Drama", "Rajinikanth, Vijay Sethupathi, Nawazuddin", "Karthik Subbaraj", listOf("Kaali hostel warden", "Simtaangaran swag", "Singaarasingam villain", "Marana Mass song")),
            Movie("t022", "Thupakki", MovieLanguage.TAMIL, 2012, "Action / Thriller", "Vijay, Kajal Aggarwal", "A.R. Murugadoss", listOf("Jagadish army intelligence", "Sleeper cell network", "12 shootouts at once in Mumbai", "I am waiting!")),
            Movie("t023", "Enthiran", MovieLanguage.TAMIL, 2010, "Sci-Fi / Action", "Rajinikanth, Aishwarya Rai", "S. Shankar", listOf("Chitti robot", "Dr. Vaseegaran", "Red chip turning evil", "Black sheep robot snake")),
            Movie("t024", "Jigarthanda DoubleX", MovieLanguage.TAMIL, 2023, "Action / Drama", "Raghava Lawrence, S.J. Suryah", "Karthik Subbaraj", listOf("Allius Caesar 1975 don", "Ray Das director", "Elephant poaching elephant sanctuary", "Climax film projection")),
            Movie("t025", "Maharaja", MovieLanguage.TAMIL, 2024, "Action / Mystery", "Vijay Sethupathi, Anurag Kashyap", "Nithilan Swaminathan", listOf("Dustbin Laxmi missing", "Barber shop owner", "Non-linear timeline twist", "Police station complaint")),
            Movie("t026", "Amaran", MovieLanguage.TAMIL, 2024, "Biopic / Action", "Sivakarthikeyan, Sai Pallavi", "Rajkumar Periasamy", listOf("Major Mukund Varadarajan", "44 Rashtriya Rifles", "Indu Rebecca Varghese", "Hey Minnale song")),
            Movie("t027", "Lover", MovieLanguage.TAMIL, 2024, "Romance / Drama", "K Manikandan, Sri Gouri Priya", "Prabhuram Vyas", listOf("Arun & Divya", "Toxic relationship breakup", "Gokarna trip", "Café business dream")),
            Movie("t028", "GOAT (The Greatest of All Time)", MovieLanguage.TAMIL, 2024, "Action / Sci-Fi", "Vijay, Prashanth, Prabhu Deva", "Venkat Prabhu", listOf("SATS squad Gandhi", "Jeevan clone son", "Moscow mission", "AI de-aging Vijay")),
            Movie("t029", "Kanguva", MovieLanguage.TAMIL, 2024, "Fantasy / Action", "Suriya, Bobby Deol", "Siva", listOf("Perachi island warrior", "Francis modern bounty hunter", "500 year connection", "Fire & shadow tribe")),
            Movie("t030", "Good Bad Ugly", MovieLanguage.TAMIL, 2025, "Action / Mass", "Ajith Kumar, Trisha", "Adhik Ravichandran", listOf("Red hair Ajith", "Japan triad connection", "Gunfight chaos", "Whistle podu swag")),

            // --- TAMIL CLASSICS (Pre-2010) ---
            Movie("t031", "Baasha", MovieLanguage.TAMIL, 1995, "Action / Drama", "Rajinikanth, Nagma, Raghuvaran", "Suresh Krissna", listOf("Manickam auto driver", "Bombay don Manik Baasha", "Mark Antony villain", "Naan autokaaran autokaaran")),
            Movie("t032", "Anniyan", MovieLanguage.TAMIL, 2005, "Action / Thriller", "Vikram, Sadha, Prakash Raj", "S. Shankar", listOf("Ambi advocate", "Remo fashion model", "Anniyan Garuda Puranam killer", "Multiple personality disorder")),
            Movie("t033", "Ghilli", MovieLanguage.TAMIL, 2004, "Action / Romance", "Vijay, Trisha, Prakash Raj", "Dharani", listOf("Saravanavelu Kabaddi player", "Muthupandi 'Hi Chellam'", "Lighthouse kidnap hideout", "Appadi Podu song")),
            Movie("t034", "Sivaji: The Boss", MovieLanguage.TAMIL, 2007, "Action / Drama", "Rajinikanth, Shriya Saran", "S. Shankar", listOf("Sivaji NRI engineer", "Adiseshan villain", "M.G. Ravichandran white skin transform", "Balleilakka song")),
            Movie("t035", "Nayagan", MovieLanguage.TAMIL, 1987, "Crime / Drama", "Kamal Haasan, Saranya", "Mani Ratnam", listOf("Velu Naicker", "Dharavi slum don", "Nallavana Kettavana?", "Thenpandi Cheemayile song")),
            Movie("t036", "Padayappa", MovieLanguage.TAMIL, 1999, "Action / Drama", "Rajinikanth, Ramya Krishnan", "K.S. Ravikumar", listOf("Neelambari antagonist", "Swing chair scene", "Granite hill discovery", "En peril padayappa")),
            Movie("t037", "Chandramukhi", MovieLanguage.TAMIL, 2005, "Horror / Comedy", "Rajinikanth, Jyothika, Vadivelu", "P. Vasu", listOf("Vettaiyan Raja", "Ganga dancer possessed", "Laka Laka Laka!", "Murugesan palace guard")),
            Movie("t038", "Siddhu / Ayan", MovieLanguage.TAMIL, 2009, "Action / Thriller", "Suriya, Tamannaah, Prabhu", "K.V. Anand", listOf("Deva smuggling courier", "Customs airport tricks", "Kamalesh villain", "Vizhi Moodi song")),
            Movie("t039", "Pithamagan", MovieLanguage.TAMIL, 2003, "Drama", "Vikram, Suriya, Sangeetha", "Bala", listOf("Chithan cemetery man", "Sakthi fraud salesman", "Ganja field fight", "Elangaathu Veesudhu song")),
            Movie("t040", "Mudhalvan", MovieLanguage.TAMIL, 1999, "Political / Drama", "Arjun, Manisha Koirala, Raghuvaran", "S. Shankar", listOf("Pughazhendhi TV journalist", "One day Chief Minister challenge", "CM Aranganathan interview", "Shakalaka Baby song")),
            Movie("t041", "Indian", MovieLanguage.TAMIL, 1996, "Action / Thriller", "Kamal Haasan, Manisha Koirala", "S. Shankar", listOf("Senapathy freedom fighter", "Varmam martial art finger strike", "Anti-corruption killings", "Maya Machindra song")),
            Movie("t042", "Moondram Pirai", MovieLanguage.TAMIL, 1982, "Drama / Romance", "Kamal Haasan, Sridevi", "Balu Mahendra", listOf("Resmi amnesia girl", "Cheenu teacher Ooty", "Railway station climax monkey act", "Kanne Kalaimane song")),
            Movie("t043", "Virumaandi", MovieLanguage.TAMIL, 2004, "Action / Drama", "Kamal Haasan, Abhirami", "Kamal Haasan", listOf("Rashomon two perspectives", "Jallikattu bull taming", "Kothala Thevar rivalry", "Unna Vida song")),
            Movie("t044", "Subramaniapuram", MovieLanguage.TAMIL, 2008, "Crime / Period", "Jai, Sasikumar, Swathi", "Sasikumar", listOf("1980s Madurai friends", "Kanavellam song", "Pariyerum betrayals", "Azhar blade attack")),
            Movie("t045", "Dhoom / Pokkiri", MovieLanguage.TAMIL, 2007, "Action / Crime", "Vijay, Asin, Prakash Raj", "Prabhu Deva", listOf("Thamizh undercover cop", "Ali Bhai mafia don", "Vasanth IPS reveal", "Dole Dole song")),
            Movie("t046", "Kannathil Muthamittal", MovieLanguage.TAMIL, 2002, "Drama / War", "R. Madhavan, Simran, P.S. Keerthana", "Mani Ratnam", listOf("Amudha adopted daughter", "Sri Lankan Tamil refugee mother search", "War zone Sri Lanka", "Vellai Pookal song")),
            Movie("t047", "Alaipayuthey", MovieLanguage.TAMIL, 2000, "Romance / Drama", "R. Madhavan, Shalini", "Mani Ratnam", listOf("Karthik & Shakti", "Train commute courtship", "Secret temple marriage", "Evano Oruvan song")),
            Movie("t048", "Boys", MovieLanguage.TAMIL, 2003, "Comedy / Musical", "Siddharth, Genelia, Bharath", "S. Shankar", listOf("Five friends rock band", "Boyz juice shop", "Girlfriend runaway marriage", "Boom Boom song")),
            Movie("t049", "Autograph", MovieLanguage.TAMIL, 2004, "Drama / Romance", "Cheran, Sneha, Gopika", "Cheran", listOf("Four stages of love school to adulthood", "Wedding invitation distribution", "Latha & Divya", "Gnabagam Varuthe song")),
            Movie("t050", "Ghajini", MovieLanguage.TAMIL, 2005, "Action / Thriller", "Suriya, Asin, Nayanthara", "A.R. Murugadoss", listOf("Sanjay Ramaswamy mobile chairman", "Short-term memory loss (15 mins)", "Polaroid photos & tattoos", "Kalvanin Kadhali song"))
        )
    }
}
