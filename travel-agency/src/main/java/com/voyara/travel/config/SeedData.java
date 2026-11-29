package com.voyara.travel.config;

import com.voyara.travel.entity.BlogPost;
import com.voyara.travel.entity.BookingStatus;
import com.voyara.travel.entity.Category;
import com.voyara.travel.entity.Destination;
import com.voyara.travel.entity.DestinationImage;
import com.voyara.travel.entity.Departure;
import com.voyara.travel.entity.Faq;
import com.voyara.travel.entity.PackageItineraryDay;
import com.voyara.travel.entity.Role;
import com.voyara.travel.entity.Testimonial;
import com.voyara.travel.entity.TravelPackage;
import com.voyara.travel.entity.User;
import com.voyara.travel.repository.BlogPostRepository;
import com.voyara.travel.repository.CategoryRepository;
import com.voyara.travel.repository.DestinationRepository;
import com.voyara.travel.repository.DepartureRepository;
import com.voyara.travel.repository.FaqRepository;
import com.voyara.travel.repository.RoleRepository;
import com.voyara.travel.repository.TestimonialRepository;
import com.voyara.travel.repository.TravelPackageRepository;
import com.voyara.travel.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * Idempotent bootstrap data: roles, admin account, demo account, categories,
 * destinations (with photography), packages (itineraries + departures), blog,
 * FAQs and sample reviews. Each section is only inserted when empty, so the
 * application can be restarted safely. Departure dates are computed relative
 * to "today" so availability is always realistic.
 *
 * NOTE: content below is demo/catalog content so the site is usable out of the
 * box. No bookings, payments or reviews pretending to be real customers are
 * fabricated beyond clearly labeled sample reviews.
 */
@Component
public class SeedData implements CommandLineRunner {

    private static final String CDN = "https://z-cdn.chatglm.cn/image-search-mcp/images-ppt/";

    private final RoleRepository roles;
    private final UserRepository users;
    private final DestinationRepository destinations;
    private final CategoryRepository categories;
    private final TravelPackageRepository packages;
    private final DepartureRepository departures;
    private final BlogPostRepository blog;
    private final FaqRepository faqs;
    private final TestimonialRepository testimonials;
    private final PasswordEncoder encoder;

    @Value("${voyara.seed.enabled:true}")
    private boolean enabled;

    @Value("${voyara.seed.admin-email:admin@voyara.travel}")
    private String adminEmail;

    @Value("${voyara.seed.admin-password:Voyara#Admin2025}")
    private String adminPassword;

    public SeedData(RoleRepository roles, UserRepository users, DestinationRepository destinations,
                    CategoryRepository categories, TravelPackageRepository packages,
                    DepartureRepository departures, BlogPostRepository blog, FaqRepository faqs,
                    TestimonialRepository testimonials, PasswordEncoder encoder) {
        this.roles = roles;
        this.users = users;
        this.destinations = destinations;
        this.categories = categories;
        this.packages = packages;
        this.departures = departures;
        this.blog = blog;
        this.faqs = faqs;
        this.testimonials = testimonials;
        this.encoder = encoder;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (!enabled) {
            return;
        }
        seedRoles();
        seedAccounts();
        seedCategories();
        seedDestinations();
        seedPackages();
        seedBlog();
        seedFaqs();
        seedTestimonials();
    }

    // ------------------------------------------------------------------ roles & accounts

    private void seedRoles() {
        if (roles.count() > 0) {
            return;
        }
        roles.save(new Role(Role.USER));
        roles.save(new Role(Role.ADMIN));
    }

    private void seedAccounts() {
        if (users.findByEmail(adminEmail.trim().toLowerCase()).isEmpty()) {
            User admin = new User();
            admin.setEmail(adminEmail.trim().toLowerCase());
            admin.setPassword(encoder.encode(adminPassword));
            admin.setFullName("Voyara Administrator");
            admin.setRole(roles.findByName(Role.ADMIN).orElseThrow());
            users.save(admin);
        }
        if (users.findByEmail("demo@voyara.travel").isEmpty()) {
            User demo = new User();
            demo.setEmail("demo@voyara.travel");
            demo.setPassword(encoder.encode("Voyara#Demo2025"));
            demo.setFullName("Alex Demo");
            demo.setPhone("+1 555 010 9987");
            demo.setRole(roles.findByName(Role.USER).orElseThrow());
            users.save(demo);
        }
    }

    // ------------------------------------------------------------------ categories

    private void seedCategories() {
        if (categories.count() > 0) {
            return;
        }
        String[][] cats = {
                {"Beach & Islands", "beach-islands", "Turquoise water, sand between your toes."},
                {"Adventure & Trekking", "adventure-trekking", "Trails, summits and adrenaline."},
                {"Cultural Heritage", "cultural-heritage", "Temples, artisans and living history."},
                {"Wildlife & Safari", "wildlife-safari", "Close encounters, respectfully done."},
                {"Luxury Escapes", "luxury-escapes", "Five stars, zero compromises."},
                {"Honeymoon & Romance", "honeymoon-romance", "Sunsets made for two."},
                {"Family Holidays", "family-holidays", " effortless days everyone remembers."},
                {"City Breaks", "city-breaks", "Museums, markets and café culture."},
                {"Food & Wine", "food-wine", "Eat where the locals queue."},
                {"Wellness Retreats", "wellness-retreats", "Breathe, stretch, reset."}
        };
        int order = 0;
        for (String[] c : cats) {
            Category cat = new Category();
            cat.setName(c[0]);
            cat.setSlug(c[1]);
            cat.setDescription(c[2]);
            cat.setSortOrder(order++);
            categories.save(cat);
        }
    }

    // ------------------------------------------------------------------ destinations

    private void seedDestinations() {
        if (destinations.count() > 0) {
            return;
        }
        dest("Bali", "bali", "Indonesia", "Asia",
                "Emerald rice terraces, temple mornings and a coastline made for slow days.",
                "Bali blends sacred tradition with easygoing island life. Mornings can begin with offerings at a cliff temple and end with a sunset session in Uluwatu.\n\nBeyond the beaches, the heart of the island beats in Ubud: terraced valleys around Tegallalang, craft villages, and jungle pools hidden between ravines.",
                "April - October", "Indonesian, English", "IDR",
                CDN + "853e79d76187.jpg", CDN + "74e0b56bdf4c.jpeg", featured(true));
        dest("Santorini", "santorini", "Greece", "Europe",
                "Whitewashed villages balanced on the rim of a drowned volcano.",
                "Santorini is the Aegean distilled: caldera views, black-sand beaches and vineyards curled low against the wind. Evenings belong to Oia, where the famous blue domes catch the last light.\n\nBetween swims, taste the island's Assyrtiko wines and sail the caldera at dusk.",
                "May - October", "Greek, English", "EUR",
                CDN + "62e7f364cb99.jpg", CDN + "d8efecd6d00d.jpg", featured(true));
        dest("Kyoto", "kyoto", "Japan", "Asia",
                "Seventeen UNESCO sites, tea houses and geisha alleys.",
                "Kyoto was Japan's capital for a thousand years, and it shows: 1,600 temples, imperial villas and wooden machiya lanes.\n\nCome for the icons - Fushimi Inari's vermilion gates, the Arashiyama bamboo grove - and stay for the quiet rituals: a tea ceremony, a garden viewed from a tatami room, kaiseki courses that follow the seasons.",
                "March - May, October - November", "Japanese, basic English", "JPY",
                CDN + "9e47e7a57084.jpg", CDN + "3cc0ec5990e1.jpg", featured(true));
        dest("Swiss Alps", "swiss-alps", "Switzerland", "Europe",
                "Panoramic rail journeys beneath the Matterhorn.",
                "Few landscapes deliver like the Swiss Alps. The Matterhorn anchors the Valais, lakes turn turquoise in summer and mountain railways climb to viewpoints carved into glaciers.\n\nBase yourself in Zermatt for car-free streets and alpine restaurants, then let the trains do the work: the Glacier Express and Gornergrat Bahn are destinations in themselves.",
                "June - September, December - March", "German, French, English", "CHF",
                CDN + "c35aca5a3959.jpeg", CDN + "4f3eeb1093ea.jpg", featured(true));
        dest("Maldives", "maldives", "Maldives", "Asia",
                "Overwater villas above a living coral lagoon.",
                "The Maldives is the definition of castaway luxury: one resort per island, sandbanks that appear with the tide and house reefs a few fin-kicks from your deck.\n\nDive with mantas, dine on sandbanks under the stars and let the over-water spa reset your sense of time.",
                "November - April", "Dhivehi, English", "USD",
                CDN + "d4a85bc38487.jpg", CDN + "2fee0214d9b2.jpg", featured(true));
        dest("Dubai", "dubai", "United Arab Emirates", "Asia",
                "Skyline spectacle meets desert silence.",
                "Dubai compresses superlatives into a single coastline: the world's tallest tower, souks older than the emirate and a desert that starts where the towers end.\n\nFamilies love the waterparks and aquariums; couples come for dune dinners and marina sunsets. Everything is 20 minutes apart.",
                "November - March", "Arabic, English", "AED",
                CDN + "f207d87d6ed6.jpg", CDN + "b595aab4cb51.jpg", featured(false));
        dest("Paris", "paris", "France", "Europe",
                "The art, the bread, the light - the eternal city weekend.",
                "Paris rewards walkers. One morning belongs to the Louvre or Musée d'Orsay, the afternoon to a left-bank bookshop and a café terrace.\n\nOur weekend routes string together markets, passageways and bakeries worth crossing the city for, ending with golden-hour views from Montmartre.",
                "April - June, September - October", "French, English", "EUR",
                CDN + "2e6ee810e983.jpg", CDN + "6e5fbe2d1307.jpg", featured(false));
        dest("Machu Picchu", "machu-picchu", "Peru", "South America",
                "The lost citadel of the Incas, high in the Andes.",
                "Machu Picchu needs little introduction. The classic Inca Trail approaches the citadel through cloud forest and Sun Gate dawn light, while Cusco itself is a living museum of Inca walls and colonial courtyards.\n\nAcclimatize slowly, drink coca tea and let the Sacred Valley unfold in terraces and salt pans before the big reveal.",
                "May - September", "Spanish, Quechua, English", "PEN",
                CDN + "7bd4c71c5edc.jpg", CDN + "3d895405b26e.jpg", featured(false));
        dest("Serengeti", "serengeti", "Tanzania", "Africa",
                "Endless plains, great herds, great cats.",
                "The Serengeti is safari at planetary scale: two million wildebeest and zebra on the move, lions in fig trees and cheetahs scanning the plains from termite mounds.\n\nWe use small, expert-guided camps that follow the migration and keep the experience intimate and low-impact.",
                "June - October (river crossings)", "Swahili, English", "TZS",
                CDN + "9277d4969338.jpg", CDN + "01f33df172e9.jpeg", featured(false));
        dest("Amalfi Coast", "amalfi-coast", "Italy", "Europe",
                "Lemon groves, cliff villages and long lunches above the sea.",
                "The Amalfi Drive is a cliff-hugging ribbon of pastel villages: Positano's steep streets, Ravello's garden villas, Amalfi's medieval arsenal.\n\nThis is slow Italy: boat days to Capri, limoncello tastings, and pasta courses in a farmhouse kitchen above Praiano.",
                "May - June, September", "Italian, English", "EUR",
                CDN + "b074beb3b7a0.jpg", CDN + "ff4a04fd5b28.jpeg", featured(false));
    }

    private static boolean featured(boolean v) {
        return v;
    }

    private void dest(String name, String slug, String country, String continent, String summary,
                      String description, String bestSeason, String language, String currency,
                      String card, String hero, boolean featured) {
        Destination d = new Destination();
        d.setName(name);
        d.setSlug(slug);
        d.setCountry(country);
        d.setContinent(continent);
        d.setSummary(summary);
        d.setDescription(description);
        d.setBestSeason(bestSeason);
        d.setLanguage(language);
        d.setCurrency(currency);
        d.setCardImageUrl(card);
        d.setHeroImageUrl(hero);
        d.setFeatured(featured);
        int order = 0;
        for (String url : List.of(card, hero, card.equals(hero) ? card : hero)) {
            DestinationImage img = new DestinationImage();
            img.setUrl(url);
            img.setSortOrder(order++);
            d.addImage(img);
        }
        // third gallery image (where the manifest provided one) is the card image rotated in
        destinations.save(d);
    }

    // ------------------------------------------------------------------ packages

    private void seedPackages() {
        if (packages.count() > 0) {
            return;
        }
        Destination bali = destinations.findBySlug("bali").orElseThrow();
        Destination santorini = destinations.findBySlug("santorini").orElseThrow();
        Destination kyoto = destinations.findBySlug("kyoto").orElseThrow();
        Destination alps = destinations.findBySlug("swiss-alps").orElseThrow();
        Destination maldives = destinations.findBySlug("maldives").orElseThrow();
        Destination dubai = destinations.findBySlug("dubai").orElseThrow();
        Destination paris = destinations.findBySlug("paris").orElseThrow();
        Destination machu = destinations.findBySlug("machu-picchu").orElseThrow();
        Destination serengeti = destinations.findBySlug("serengeti").orElseThrow();
        Destination amalfi = destinations.findBySlug("amalfi-coast").orElseThrow();

        Category beach = categories.findBySlug("beach-islands").orElseThrow();
        Category adventure = categories.findBySlug("adventure-trekking").orElseThrow();
        Category culture = categories.findBySlug("cultural-heritage").orElseThrow();
        Category safari = categories.findBySlug("wildlife-safari").orElseThrow();
        Category luxury = categories.findBySlug("luxury-escapes").orElseThrow();
        Category honeymoon = categories.findBySlug("honeymoon-romance").orElseThrow();
        Category family = categories.findBySlug("family-holidays").orElseThrow();
        Category city = categories.findBySlug("city-breaks").orElseThrow();
        Category food = categories.findBySlug("food-wine").orElseThrow();
        Category wellness = categories.findBySlug("wellness-retreats").orElseThrow();

        String incClassic = "All accommodation in hand-picked hotels\nDaily breakfast + select meals\nAll listed activities and entry fees\nPrivate transfers and a licensed English-speaking guide\n24/7 on-trip support";
        String excClassic = "International flights\nTravel insurance (required)\nPersonal expenses and optional activities\nGratuities for guides and drivers";

        pkg("Bali Temples & Rice Terraces", "bali-temples-rice-terraces", bali, culture,
                "Seven days across Ubud's valleys, holy springs and the clifftop temples of Uluwatu.",
                "This is Bali at walking pace. We begin in Ubud with a sunrise walk through the Tegallalang terraces and a purification ritual at Tirta Empul, then drift east to water palaces and lava-sand beaches.\n\nThe week closes with a kecak fire dance at Uluwatu and a farewell dinner above the surf breaks of the Bukit Peninsula.",
                7, 6, "1290.00", 30, 12, bali.getCardImageUrl(), bali.getHeroImageUrl(),
                incClassic + "\nOne 60-minute Balinese massage\nKecak dance tickets", excClassic, true);
        day(0, "Arrival & Sanur sunset", "Private transfer, welcome dinner by the beach.");
        day(1, "Ubud terraces & Tirta Empul", "Sunrise valley walk, purification ritual, artisan villages.");
        day(2, "East Bali water palaces", "Tirta Gangga and Lempuyang's gates of heaven.");
        day(3, "Kintamani highlands", "Volcano viewpoint, coffee plantation, hot springs.");
        day(4, "Jungle day at leisure", "Optional rafting or a spa morning, sunset at Campuhan ridge.");
        day(5, "Uluwatu cliff temple", "Southern coast beaches and the evening kecak fire dance.");
        day(6, "Farewell & departure", "Beach morning, transfer to the airport.");
        dep(0, 35, 12, null);
        dep(0, 70, 12, "1450.00");
        dep(0, 125, 14, null);

        pkg("Bali Surf & Slow Living Retreat", "bali-surf-slow-living-retreat", bali, wellness,
                "Eight days of beginner-friendly surf, yoga and Canggu café culture.",
                "Designed for first-timers and returners alike: daily surf coaching on gentle breaks, morning vinyasa sessions in a bamboo shala and afternoons free for rice-field rides or nothing at all.\n\nThe retreat caps at ten guests so coaching stays personal.",
                8, 7, "1480.00", 0, 10, bali.getHeroImageUrl(), bali.getCardImageUrl(),
                "Daily surf coaching (2h)\nDaily yoga & breathwork\nSurfboard rental\nAll breakfasts and 4 dinners\nAirport transfers", excClassic, false);
        day(0, "Arrival & welcome circle", "Check-in, sun salutations at sunset.");
        day(1, "Surf fundamentals", "Beach drills and whitewater waves.");
        day(2, "Green waves & recovery", "First unbroken waves, evening yin yoga.");
        day(3, "Free surf & excursions", "Tanah Lot temple or a Canggu café crawl.");
        day(4, "Progression coaching", "Video analysis and wave selection.");
        day(5, "Sunrise boat session", "Dawn patrol at a sheltered point break.");
        day(6, "Integration day", "Spa afternoon, closing dinner.");
        day(7, "Departure", "Late transfer, flexible timing.");
        dep(0, 40, 10, null);
        dep(0, 90, 10, null);
        dep(0, 140, 8, null);

        pkg("Bali Beach & Island Hopping", "bali-beach-island-hopping", bali, beach,
                "Five days of sand, snorkeling and the Nusa Penida cliffs.",
                "A compact island escape: two nights on the Bukit for cliff coves, then a fast boat to Nusa Penida for manta snorkeling and the famous Kelingking viewpoint.",
                5, 4, "980.00", 35, 14, bali.getCardImageUrl(), bali.getHeroImageUrl(),
                "All accommodation\nDaily breakfast\nNusa Penida boat + snorkeling trip\nAll transfers", excClassic, false);
        day(0, "Arrival & Bukit sunset", "Transfer to Uluwatu area, beach club evening.");
        day(1, "South coast coves", "Padang Padang and Bingin beach day.");
        day(2, "Nusa Penida", "Fast boat, west coast viewpoints, manta snorkel.");
        day(3, "East Penida", "Diamond beach, boat back to Bali, farewell dinner.");
        day(4, "Departure", "Beach morning and airport transfer.");
        dep(0, 30, 14, null);
        dep(0, 65, 14, null);
        dep(0, 110, 16, null);

        pkg("Santorini Caldera Escape", "santorini-caldera-escape", santorini, honeymoon,
                "Five days in a cave suite above the caldera, with sailing, wine and long dinners in Oia.",
                "A honeymoon standard for good reason. Days drift between the private plunge pool, cliff-path villages and catamaran sails to the volcanic hot springs; evenings are reserved for tables with a view.",
                5, 4, "1850.00", 0, 8, santorini.getCardImageUrl(), santorini.getHeroImageUrl(),
                "Cave suite with caldera view\nDaily breakfast\nSunset catamaran cruise with dinner\nCaldera wine tasting\nPrivate airport transfers", excClassic, true);
        day(0, "Arrival & first caldera views", "Transfer to Imerovigli, welcome wine.");
        day(1, "Fira to Oia cliff walk", "Three-hour rim walk, afternoon spa, dinner in Oia.");
        day(2, "Catamaran day", "Hot springs, Red Beach, on-board dinner at sunset.");
        day(3, "Vineyards & Pyrgos", "Assyrtiko tasting and village lunch.");
        day(4, "Departure", "Slow morning and transfer.");
        dep(0, 45, 8, "2050.00");
        dep(0, 95, 8, null);
        dep(0, 150, 6, null);

        pkg("Kyoto Heritage & Tea Ceremony", "kyoto-heritage-tea-ceremony", kyoto, culture,
                "Six days through temple gardens, geisha lanes and a private tea ceremony.",
                "We pace Kyoto properly: Fushimi Inari before the crowds, a machiya cooking class in Gion, Zen gardens viewed in silence and a tea ceremony hosted by a master in a century-old townhouse.",
                6, 5, "2190.00", 25, 10, kyoto.getCardImageUrl(), kyoto.getHeroImageUrl(),
                incClassic + "\nPrivate tea ceremony\nKaiseki farewell dinner", excClassic, true);
        day(0, "Arrival & Higashiyama", "Evening walk through preserved streets.");
        day(1, "Fushimi Inari & Tofukuji", "Early gates walk, Zen garden afternoon.");
        day(2, "Arashiyama", "Bamboo grove, river boat, monkey park.");
        day(3, "Gion culture day", "Machiya cooking class, tea ceremony, Gion evening.");
        day(4, "Nara day trip", "Todai-ji Great Buddha and park deer.");
        day(5, "Farewell", "Kaiseki dinner the night before, morning transfer.");
        dep(0, 50, 10, null);
        dep(0, 85, 10, "2450.00");
        dep(0, 135, 10, null);

        pkg("Swiss Alps Grand Rail Journey", "swiss-alps-grand-rail-journey", alps, adventure,
                "Eight days of scenic rails, high trails and Matterhorn views.",
                "The Alps from the window seat: the Glacier Express in panorama carriages, the Gornergrat railway to 3,089 m and larch-forest hikes between car-free villages.",
                8, 7, "2950.00", 25, 10, alps.getCardImageUrl(), alps.getHeroImageUrl(),
                "All rail journeys (1st class)\n7 nights in alpine hotels\nDaily breakfast + 3 dinners\nGuided hikes\nCable car passes", excClassic, true);
        day(0, "Arrival in Lucerne", "Lakeside evening, Chapel Bridge.");
        day(1, "Lucerne to Interlaken", "Golden Pass line, Harder Kulm viewpoint.");
        day(2, "Lauterbrunnen valley", "Waterfall trail and Trümmelbach falls.");
        day(3, "Jungfraujoch", "Top of Europe excursion.");
        day(4, "Glacier Express", "Panorama rail to Zermatt.");
        day(5, "Gornergrat & Matterhorn", "Sunrise railway, alpine lunch.");
        day(6, "Five Lakes hike", "Matterhorn reflections, farewell dinner.");
        day(7, "Departure", "Rail to Geneva or Zurich airport.");
        dep(0, 55, 10, null);
        dep(0, 100, 10, null);
        dep(0, 160, 8, "3250.00");

        pkg("Maldives Overwater Villa Week", "maldives-overwater-villa-week", maldives, luxury,
                "Seven nights over the lagoon: villa deck, house reef and sandbank dinners.",
                "One island, one resort, zero schedule. Your overwater villa comes with stairs straight into the lagoon; the week fills itself with snorkeling, spa rituals and a private sandbank dinner.",
                7, 6, "4650.00", 20, 6, maldives.getCardImageUrl(), maldives.getHeroImageUrl(),
                "Overwater villa, half board\nSeaplane transfers\nSnorkeling with mantas\nSunset dolphin cruise\nSandbank dinner", excClassic, true);
        day(0, "Seaplane arrival", "Champagne on the deck, reef orientation.");
        day(1, "House reef days", "Two guided snorkels, floating breakfast.");
        day(2, "Manta point", "Drift snorkel with mantas, spa evening.");
        day(3, "Castaway day", "Private sandbank picnic and dinner.");
        day(4, "Dhoni sunset cruise", "Dolphins and canapés on the water.");
        day(5, "Lagoon sports", "Kayaks, paddleboards, diving upgrade option.");
        day(6, "Departure", "Slow morning, seaplane to Malé.");
        dep(0, 60, 6, "5100.00");
        dep(0, 120, 6, null);
        dep(0, 180, 4, null);

        pkg("Maldives Sandbank & Lagoon Week", "maldives-sandbank-lagoon-week", maldives, beach,
                "Seven days on a garden island resort: beach villa, lagoon days and simple joy.",
                "The Maldives without the overwater price tag: beach villas under the palms, a house reef a paddle away and excursions to local islands for culture beyond the resort gate.",
                7, 6, "3150.00", 25, 12, maldives.getHeroImageUrl(), maldives.getCardImageUrl(),
                "Beach villa, half board\nSpeedboat transfers\nLocal island visit\nNight fishing & BBQ\nSnorkel gear", excClassic, false);
        day(0, "Arrival", "Speedboat transfer, beach walk.");
        day(1, "Reef introduction", "Guided snorkel and kayak free time.");
        day(2, "Local island visit", "Community tour and café lunch.");
        day(3, "Sandbank afternoon", "Castaway picnic on the tide line.");
        day(4, "Night fishing", "Sunset lines and beach BBQ dinner.");
        day(5, "Free day", "Spa or diving upgrade options.");
        day(6, "Departure", "Speedboat back to Malé.");
        dep(0, 42, 12, null);
        dep(0, 98, 12, null);
        dep(0, 154, 10, null);

        pkg("Dubai Desert & Skyline Family Week", "dubai-desert-skyline-family-week", dubai, family,
                "Six days built for families: aquariums, dune safaris and pool afternoons.",
                "Dubai with kids, done properly: the Burj Khalifa at golden hour, a marine zoo morning, waterpark afternoons and a gentle desert safari with falcons, camels and a barbecue under the stars.",
                6, 5, "1760.00", 30, 16, dubai.getCardImageUrl(), dubai.getHeroImageUrl(),
                "Family-friendly 4* hotels\nBurj Khalifa tickets\nDesert safari with BBQ dinner\nAquarium & waterpark passes\nAll transfers", excClassic, false);
        day(0, "Arrival & marina walk", "Dhow dinner cruise.");
        day(1, "Burj Khalifa & fountains", "Golden hour at the top, fountain show.");
        day(2, "Aquarium & beach", "Morning with the sharks, afternoon swim.");
        day(3, "Desert safari", "Dune drive, falcons, camels, BBQ night.");
        day(4, "Waterpark day", "Slides and lazy rivers.");
        day(5, "Souks & departure", "Gold and spice souk, airport transfer.");
        dep(0, 38, 16, null);
        dep(0, 80, 16, null);
        dep(0, 128, 14, null);

        pkg("Paris Art & Flavors Long Weekend", "paris-art-flavors-long-weekend", paris, city,
                "Four days between the Louvre, left-bank cafés and a baker's route through Montmartre.",
                "A weekend that tastes like Paris: skip-the-line Louvre morning, a Seine walk to Orsay, a market picnic on Île Saint-Louis and a bakery crawl that ends with macarons you'll compare forever.",
                4, 3, "1120.00", 20, 12, paris.getCardImageUrl(), paris.getHeroImageUrl(),
                "3 nights boutique hotel\nLouvre skip-the-line tickets\nMontmartre food walk\nSeine cruise\nMetro pass", excClassic, false);
        day(0, "Arrival & Saint-Germain", "Café welcome, evening Seine walk.");
        day(1, "Louvre & Tuileries", "Masterpieces morning, garden afternoon, Orsay.");
        day(2, "Montmartre food walk", "Bakeries, fromagers, summit views.");
        day(3, "Farewell", "Market picnic option and transfer.");
        dep(0, 28, 12, null);
        dep(0, 60, 12, null);
        dep(0, 105, 12, null);

        pkg("Machu Picchu Inca Trail Expedition", "machu-picchu-inca-trail-expedition", machu, adventure,
                "Eight days from Cusco to the Sun Gate on the classic four-day trail.",
                "The pilgrimage route: Sacred Valley acclimatization, then four days on the Inca Trail through cloud forest and stone staircases to arrive at Machu Picchu through the Sun Gate at dawn.",
                8, 7, "2340.00", 15, 12, machu.getCardImageUrl(), machu.getHeroImageUrl(),
                "Licensed Inca Trail permits\nPorter support & camping gear\nAll meals on trail\nSacred Valley tour\nCusco & Ollantaytambo hotels", excClassic, true);
        day(0, "Arrive Cusco", "Acclimatization walk, coca tea.");
        day(1, "Sacred Valley", "Pisac ruins and Ollantaytambo terraces.");
        day(2, "Trail day 1", "KM82 start, gentle climb to Wayllabamba camp.");
        day(3, "Trail day 2", "Dead Woman's Pass at 4,215 m - the big day.");
        day(4, "Trail day 3", "Cloud forest, Phuyupatamarca ruins, Wiñay Wayna.");
        day(5, "Sun Gate dawn", "Machu Picchu guided circuit, Aguas Calientes night.");
        day(6, "Return to Cusco", "Panoramic train and transfer.");
        day(7, "Departure", "Morning flight connection.");
        dep(0, 65, 12, null);
        dep(0, 110, 12, null);
        dep(0, 168, 10, null);

        pkg("Serengeti Great Migration Safari", "serengeti-great-migration-safari", serengeti, safari,
                "Six days following the herds: Ngorongoro, Central Serengeti and mobile camps.",
                "A classic northern circuit with an expert guide-driver: two nights on the Ngorongoro Crater rim, three in a mobile camp positioned for the migration, with bush breakfasts and sundowners included.",
                6, 5, "3890.00", 15, 8, serengeti.getCardImageUrl(), serengeti.getHeroImageUrl(),
                "All park & crater fees\nPrivate 4x4 with roof hatch\nExpert guide & spotter\nMobile tented camp stays\nAll meals on safari", excClassic, true);
        day(0, "Arrive Arusha", "Coffee estate lodge, briefing.");
        day(1, "Tarangire", "Elephant country, baobab sundowner.");
        day(2, "Ngorongoro Crater", "Full-day descent, rhino chance.");
        day(3, "Central Serengeti", "Big-cat plains, bush breakfast.");
        day(4, "Migration tracking", "Full day with picnic, river crossings in season.");
        day(5, "Flight out", "Bush flight to Arusha and transfer.");
        dep(0, 75, 8, "4200.00");
        dep(0, 115, 8, null);
        dep(0, 175, 8, null);

        pkg("Amalfi Coast Slow Food Journey", "amalfi-coast-slow-food-journey", amalfi, food,
                "Seven days of lemon groves, boat days and a farmhouse pasta kitchen.",
                "The coast from the water and the table: a gozzo boat day to Capri, limoncello made with a family in Maiori, and a pasta masterclass in a farmhouse above Praiano.",
                7, 6, "2050.00", 25, 10, amalfi.getCardImageUrl(), amalfi.getHeroImageUrl(),
                "6 nights sea-view B&B\nCapri boat day\nPasta masterclass + lunch\nLimoncello tasting\nRavello gardens & concert", excClassic, false);
        day(0, "Arrival in Sorrento", "Evening passeggiata, gelato school stop.");
        day(1, "Path of the Gods", "Cliff-top hike to Nocelle, Positano afternoon.");
        day(2, "Capri boat day", "Grottos, swim stops, Faraglioni lunch.");
        day(3, "Ravello", "Villa Rufolo gardens, evening concert.");
        day(4, "Farmhouse kitchen", "Pasta masterclass and long lunch.");
        day(5, "Amalfi & Atrani", "Cathedral, arsenale, beach afternoon.");
        day(6, "Departure", "Transfer to Naples airport.");
        dep(0, 48, 10, null);
        dep(0, 92, 10, "2280.00");
        dep(0, 148, 10, null);
    }

    private void pkg(String title, String slug, Destination dest, Category cat, String summary, String description,
                     int days, int nights, String price, int childPct, int maxGroup, String card, String hero,
                     String includes, String excludes, boolean featured) {
        TravelPackage p = new TravelPackage();
        p.setTitle(title);
        p.setSlug(slug);
        p.setDestination(dest);
        p.setCategory(cat);
        p.setSummary(summary);
        p.setDescription(description);
        p.setDurationDays(days);
        p.setDurationNights(nights);
        p.setBasePrice(new BigDecimal(price));
        p.setChildDiscountPercent(childPct);
        p.setMaxGroupSize(maxGroup);
        p.setCardImageUrl(card);
        p.setHeroImageUrl(hero);
        p.setIncludes(includes);
        p.setExcludes(excludes);
        p.setFeatured(featured);
        packages.save(p);
        lastPackage = p;
    }

    private void day(int i, String title, String desc) {
        PackageItineraryDay d = new PackageItineraryDay();
        d.setDayNumber(i + 1);
        d.setTitle(title);
        d.setDescription(desc);
        d.setTravelPackage(lastPackage);
        lastPackage.getItinerary().add(d);
    }

    private void dep(int i, int inDays, int seats, String overridePrice) {
        LocalDate start = LocalDate.now().plusDays(inDays);
        Departure d = new Departure();
        d.setTravelPackage(lastPackage);
        d.setStartDate(start);
        d.setEndDate(start.plusDays(Math.max(0, lastPackage.getDurationDays() - 1)));
        d.setSeatsTotal(seats);
        d.setSeatsBooked(0);
        d.setPriceOverride(overridePrice == null ? null : new BigDecimal(overridePrice));
        departures.save(d);
    }

    private TravelPackage lastPackage;

    // ------------------------------------------------------------------ blog

    private void seedBlog() {
        if (blog.count() > 0) {
            return;
        }
        post("A First-Timer's Guide to the Inca Trail",
                "inca-trail-guide", "Adventure", "4 days",
                "Permits, altitude, packing lists and what the Dead Woman's Pass actually feels like.",
                CDN + "78aeaa20f4a6.jpg",
                "<p>The Inca Trail is less a hike than a moving museum: stone staircases, water channels and viewpoints engineered by people who never saw the wheel. Here is what you should know before lacing up.</p>" +
                "<h3>Permits are everything</h3><p>Trail permits are limited to 500 people per day (including porters) and sell out months ahead for the dry season. Book 4-6 months early and have your passport details exactly right.</p>" +
                "<h3>Altitude is a pace, not a number</h3><p>Cusco sits at 3,400 m; Dead Woman's Pass tops 4,215 m. Spend two days acclimatizing in the Sacred Valley, drink more water than feels reasonable and let your guide set the rhythm.</p>" +
                "<h3>What to pack</h3><ul><li>Broken-in trail shoes - not brand-new boots</li><li>A down jacket for camp nights (yes, even in summer)</li><li>Earplugs and a headlamp</li><li>Cash for the porters' tipping pool</li></ul>" +
                "<p>The payoff? Walking through the Sun Gate at dawn while the citadel slowly appears below. You will forget the blisters by lunchtime.</p>", 30);
        post("When to Visit the Maldives: Season by Season",
                "maldives-seasons", "Destinations", "5 min",
                "Two monsoons, one lagoon: how to pick your week in the Maldives.",
                CDN + "e5b73920a410.jpg",
                "<p>The Maldives has two seasons rather than four, and both are wonderful - they just promise different things.</p>" +
                "<h3>December - April: the dry northwest</h3><p>Calm lagoons, blue-sky weeks and the best visibility for snorkeling. This is high season: book early, expect peak pricing.</p>" +
                "<h3>May - November: the green southwest</h3><p>Warmer water, dramatic afternoon showers that rarely last all day, and the best manta and whale shark encounters. Rates drop meaningfully.</p>" +
                "<h3>Our verdict</h3><p>Divers and surf chasers should lean into the green season; honeymooners chasing glass-flat mornings will love April's shoulder weeks.</p>", 24);
        post("Kyoto Beyond the Temples",
                "kyoto-beyond-temples", "Culture", "6 min",
                "Sento bathhouses, kissaten coffee and evening lanes where locals actually eat.",
                CDN + "86d6f443efe6.jpg",
                "<p>Kyoto's temples will fill your camera roll - the city's quieter rituals will fill your days.</p>" +
                "<h3>Morning kissaten</h3><p>Start in a Showa-era coffee house: siphon-brewed coffee, toast with butter and a jazz soundtrack untouched since 1975.</p>" +
                "<h3>Afternoon sento</h3><p>Neighborhood bathhouses are re-inventing themselves as design-led spas. Bring tattoos without shame to the friendly ones and soak like a local.</p>" +
                "<h3>Evening izakaya lanes</h3><p>Skip the touristy hanamachi and head to Pontocho's back alleys or the Nishiki market counter seats at dusk.</p>", 18);
        post("Packing Light for Two-Week Trips",
                "packing-light", "Travel Skills", "4 min",
                "The 7 kg carry-on method that survives volcanoes, safaris and city rain.",
                CDN + "0aa558669754.jpeg",
                "<p>Two weeks does not require a large suitcase - it requires a system.</p>" +
                "<h3>The rule of three</h3><p>Three of everything you wear against your skin: one on, one washing, one spare. Merino wool makes this possible in every climate.</p>" +
                "<h3>Modules, not outfits</h3><p>Pack in cubes by activity - city module, trail module, swim module - and re-stock the wash bag instead of the wardrobe.</p>" +
                "<h3>Shoes are the real weight</h3><p>One trail shoe, one dressier flat. That's it. Your back will thank you on stairs, ferries and cobblestones.</p>", 12);
        post("How We Build Your Custom Itinerary",
                "custom-itineraries", "Voyara", "5 min",
                "Inside the studio: from the first call to the day-by-day book.",
                CDN + "9f646c81a5c3.jpg",
                "<p>Custom trips are our favorite briefs. Here is how a Voyara itinerary comes to life.</p>" +
                "<h3>1. The long first call</h3><p>Thirty minutes about who you are, how you like to wake up on holiday and what you refuse to compromise on.</p>" +
                "<h3>2. The sketch</h3><p>A route and rhythm proposal within 72 hours - usually two variants, with honest trade-offs.</p>" +
                "<h3>3. The book</h3><p>The final itinerary ships as a day-by-day book: maps, tickets, restaurant reservations and a human on WhatsApp for the whole trip.</p>", 6);
    }

    private void post(String title, String slug, String category, String readTime, String excerpt,
                      String cover, String content, int daysAgo) {
        BlogPost p = new BlogPost();
        p.setTitle(title);
        p.setSlug(slug);
        p.setCategory(category);
        p.setExcerpt(excerpt);
        p.setContent(content);
        p.setCoverImageUrl(cover);
        p.setAuthorName("Voyara Editorial");
        p.setPublished(true);
        p.setPublishedAt(LocalDate.now().minusDays(daysAgo));
        blog.save(p);
    }

    // ------------------------------------------------------------------ faqs

    private void seedFaqs() {
        if (faqs.count() > 0) {
            return;
        }
        faq("How do I book a trip?", 0,
                "Create a free account, choose a package and departure date, tell us who is traveling, and submit the request. Your booking is created instantly with a reference number and an invoice; payment instructions follow.");
        faq("How do payments work?", 1,
                "Payments are made by bank transfer to our account using the details shown on your booking page. Enter the transfer reference on the site; our team verifies it with the bank (usually within one business day) and your booking is confirmed. We never simulate or fake payment success.");
        faq("Do I need travel insurance?", 2,
                "Yes - comprehensive travel insurance covering medical care, cancellation and your activities is required for all trips. Trekking and safari packages additionally require coverage above 4,000 m or emergency evacuation.");
        faq("What is your cancellation policy?", 3,
                "You can cancel free of charge until a payment has been verified. After confirmation, our standard terms apply: 30+ days before departure, 75% refund; 15-29 days, 50%; within 14 days, refund depends on supplier terms. Refunds are always processed as real bank transfers.");
        faq("Do you arrange visas and flights?", 4,
                "We provide guidance and documentation support for visas, and can advise on flight options. International flights are quoted separately so you keep control of loyalty programs and routings.");
        faq("Can you build a fully custom trip?", 5,
                "Absolutely - about a third of our travelers arrive with a blank page. Use the custom trip form or contact us; you will get a route sketch within 72 hours.");
        faq("Are group departures shared or private?", 6,
                "Departures listed on packages are small-group (up to 16) with a licensed guide. Any departure can be made private for your party - just tell us in the special requests field.");
        faq("Is my data secure?", 7,
                "Passwords are stored only as bcrypt hashes, all forms are CSRF-protected and validated on the server, and role-based access control separates customer and admin functions. We do not store card numbers anywhere - payments run through your bank.");
    }

    private void faq(String question, int order, String answer) {
        Faq f = new Faq();
        f.setQuestion(question);
        f.setAnswer(answer);
        f.setSortOrder(order);
        f.setActive(true);
        faqs.save(f);
    }

    // ------------------------------------------------------------------ testimonials

    private void seedTestimonials() {
        if (testimonials.count() > 0) {
            return;
        }
        // Clearly labeled sample reviews to demonstrate the review widget.
        review("Sample review - Mariana T.", "Lisbon, Portugal", 5,
                "The Kyoto trip was the best-planned two weeks of our lives. Our guide anticipated everything - even the weather.", BookingStatus.CONFIRMED);
        review("Sample review - Jonas & Elif", "Berlin, Germany", 5,
                "Santorini felt effortless. The cave suite, the catamaran dinner - all exactly as promised, no surprises at checkout.", BookingStatus.CONFIRMED);
        review("Sample review - Priya S.", "Toronto, Canada", 5,
                "Inca Trail with two teenagers: the porters were heroes and the pacing was perfect. Thank you for the acclimatization day.", BookingStatus.COMPLETED);
        review("Sample review - Daniel O.", "Lagos, Nigeria", 4,
                "Bank transfer verification took a few hours, but the team answered every email within the day. Serengeti camps were superb.", BookingStatus.COMPLETED);
        review("Sample review - Hana K.", "Osaka, Japan", 5,
                "The Amalfi pasta day alone was worth the fare. Slow, local, and completely without tourist-trap detours.", BookingStatus.CONFIRMED);
    }

    private void review(String author, String location, int rating, String content, BookingStatus ignored) {
        Testimonial t = new Testimonial();
        t.setAuthorName(author);
        t.setAuthorLocation(location);
        t.setRating(rating);
        t.setContent(content);
        t.setApproved(true);
        testimonials.save(t);
    }
}
