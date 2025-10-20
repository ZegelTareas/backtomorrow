package com.robotech.config;

import com.robotech.models.Role;
import com.robotech.models.User;
import com.robotech.models.Club;
import com.robotech.repositories.RoleRepository;
import com.robotech.repositories.UserRepository;
import com.robotech.repositories.ClubRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.Set;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final RoleRepository roleRepository;
    private final UserRepository userRepository;
    private final ClubRepository clubRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) throws Exception {
        // Crear roles básicos
        if (roleRepository.count() == 0) {
            Role adminRole = new Role();
            adminRole.setNombre("ROLE_ADMIN");
            roleRepository.save(adminRole);

            Role clubOwnerRole = new Role();
            clubOwnerRole.setNombre("ROLE_CLUB_OWNER");
            roleRepository.save(clubOwnerRole);

            Role judgeRole = new Role();
            judgeRole.setNombre("ROLE_JUDGE");
            roleRepository.save(judgeRole);

            Role competitorRole = new Role();
            competitorRole.setNombre("ROLE_COMPETITOR");
            roleRepository.save(competitorRole);

            Role userRole = new Role();
            userRole.setNombre("ROLE_USER");
            roleRepository.save(userRole);
        }

        // Crear admin por defecto
        if (userRepository.findByEmail("admin@robotech.com").isEmpty()) {
            Role adminRole = roleRepository.findByNombre("ROLE_ADMIN").orElseThrow();
            
            User admin = new User();
            admin.setNombre("Administrador");
            admin.setApellido("Sistema");
            admin.setEmail("admin@robotech.com");
            admin.setPassword(passwordEncoder.encode("admin123"));
            admin.setEstado("APROBADO");
            admin.setRoles(Set.of(adminRole));
            
            userRepository.save(admin);
        }

        // Crear club de ejemplo
        if (clubRepository.count() == 0) {
            Club club = new Club();
            club.setNombre("RoboTech Club Central");
            club.setDescripcion("Club principal de RoboTech");
            club.setCiudad("Lima");
            club.setPais("Perú");
            
            clubRepository.save(club);
        }
        
     // Agregar después de crear el club de ejemplo:
     // Crear un club owner de ejemplo
     if (userRepository.findByEmail("owner@club.com").isEmpty()) {
         Role clubOwnerRole = roleRepository.findByNombre("ROLE_CLUB_OWNER").orElseThrow();
         Role competitorRole = roleRepository.findByNombre("ROLE_COMPETITOR").orElseThrow();
         
         User clubOwner = new User();
         clubOwner.setNombre("Club");
         clubOwner.setApellido("Owner");
         clubOwner.setEmail("owner@club.com");
         clubOwner.setPassword(passwordEncoder.encode("owner123"));
         clubOwner.setEstado("APROBADO");
         clubOwner.setRoles(Set.of(clubOwnerRole, competitorRole));
         
         User savedOwner = userRepository.save(clubOwner);
         
         // Asignar el club al owner
         Club club = clubRepository.findAll().get(0);
         club.setOwner(savedOwner);
         clubRepository.save(club);
     }
    }
}