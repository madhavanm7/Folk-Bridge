package com.folkbridge.config;

import com.folkbridge.artform.entity.ArtForm;
import com.folkbridge.artform.repository.ArtFormRepository;
import com.folkbridge.auth.entity.User;
import com.folkbridge.auth.repository.UserRepository;
import com.folkbridge.organizer.entity.Organizer;
import com.folkbridge.organizer.repository.OrganizerRepository;
import com.folkbridge.performer.entity.Performer;
import com.folkbridge.performer.repository.PerformerRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;
import java.util.Set;

/**
 * Dev-profile demo data seeder: ~60 performers around Trichy, Thanjavur, Madurai,
 * Pudukkottai and Salem, plus one ADMIN and one ORGANIZER for smoke testing.
 * Runs only with the {@code dev} profile.
 */
@Component
@Profile("dev")
public class DevDataSeeder implements CommandLineRunner {

    private static final double[][] CITIES = {
            {10.7905, 78.7047}, // Trichy
            {10.7850, 79.1378}, // Thanjavur
            {9.9252, 78.1198},  // Madurai
            {10.3841, 78.8214}, // Pudukkottai
            {11.6643, 78.1461}  // Salem
    };

    private final UserRepository userRepository;
    private final PerformerRepository performerRepository;
    private final OrganizerRepository organizerRepository;
    private final ArtFormRepository artFormRepository;
    private final BCryptPasswordEncoder passwordEncoder;

    @Autowired
    public DevDataSeeder(UserRepository userRepository,
                         PerformerRepository performerRepository,
                         OrganizerRepository organizerRepository,
                         ArtFormRepository artFormRepository,
                         BCryptPasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.performerRepository = performerRepository;
        this.organizerRepository = organizerRepository;
        this.artFormRepository = artFormRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        if (userRepository.count() > 0L) {
            return; // already seeded
        }
        List<ArtForm> artForms = artFormRepository.findAll();
        if (artForms.isEmpty()) {
            return;
        }

        int index = 0;
        for (int city = 0; city < CITIES.length; city++) {
            double baseLat = CITIES[city][0];
            double baseLng = CITIES[city][1];
            for (int i = 0; i < 12; i++) { // 12 per city × 5 cities = 60
                String email = "performer" + index + "@folkbridge.dev";
                User user = new User(email, passwordEncoder.encode("password123"), User.Role.PERFORMER);
                user = userRepository.save(user);

                // deterministic jitter around the city centre
                double lat = baseLat + ((index % 7) - 3) * 0.04;
                double lng = baseLng + ((index % 5) - 2) * 0.05;

                Performer performer = new Performer(
                        user, "Performer " + index,
                        (index % 2 == 0) ? Performer.Type.INDIVIDUAL : Performer.Type.GROUP,
                        1 + (index % 6), // group size 1..6
                        index % 25,      // experience 0..24
                        cityName(city),
                        BigDecimal.valueOf(lat), BigDecimal.valueOf(lng));
                performer.setBio("Traditional folk performer based in " + cityName(city) + ".");
                performer.setArtForms(Set.of(
                        artForms.get(index % artForms.size()),
                        artForms.get((index + 1) % artForms.size())));
                performerRepository.save(performer);
                index++;
            }
        }

        // One ADMIN and one ORGANIZER for smoke testing.
        User admin = new User("admin@folkbridge.dev", passwordEncoder.encode("admin12345"), User.Role.ADMIN);
        userRepository.save(admin);

        User orgUser = new User("organizer@folkbridge.dev", passwordEncoder.encode("organizer12345"), User.Role.ORGANIZER);
        orgUser = userRepository.save(orgUser);
        organizerRepository.save(new Organizer(
                orgUser, "Heritage Festivals", "Trichy", "+91 90000 00000"));

        System.out.println("[DevDataSeeder] Seeded " + index + " demo performers + admin + organizer");
    }

    private static String cityName(int city) {
        return switch (city) {
            case 0 -> "Trichy";
            case 1 -> "Thanjavur";
            case 2 -> "Madurai";
            case 3 -> "Pudukkottai";
            case 4 -> "Salem";
            default -> "Unknown";
        };
    }
}
