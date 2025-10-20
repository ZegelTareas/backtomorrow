package com.robotech.security;

import com.robotech.dto.AuthResponse;
import com.robotech.dto.LoginRequest;
import com.robotech.dto.RegisterRequest;
import com.robotech.models.*;
import com.robotech.repositories.*;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final ClubRepository clubRepository;
    private final SolicitudClubRepository solicitudClubRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    @Transactional
    public void register(RegisterRequest request) {
        if (userRepository.findByEmail(request.getEmail()).isPresent()) {
            throw new RuntimeException("El email ya está registrado");
        }

        Role roleUser = roleRepository.findByNombre("ROLE_USER")
                .orElseGet(() -> {
                    Role newRole = new Role();
                    newRole.setNombre("ROLE_USER");
                    return roleRepository.save(newRole);
                });

        Set<Role> rolesToAssign = new HashSet<>();
        rolesToAssign.add(roleUser);

        if (request.getRoles() != null && !request.getRoles().isEmpty()) {
            for (String roleName : request.getRoles()) {
                String normalizedRole = roleName.trim().toUpperCase(Locale.ROOT);
                String fullRoleName = normalizedRole.startsWith("ROLE_") ? normalizedRole : "ROLE_" + normalizedRole;
                
                Role role = roleRepository.findByNombre(fullRoleName)
                        .orElseGet(() -> {
                            Role newRole = new Role();
                            newRole.setNombre(fullRoleName);
                            return roleRepository.save(newRole);
                        });
                rolesToAssign.add(role);
            }
        }

        User user = new User();
        user.setNombre(request.getNombre());
        user.setApellido(request.getApellido());
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setFotoPerfil(request.getFotoPerfil());
        user.setEstado("PENDIENTE");
        user.setRoles(rolesToAssign);
        user.setClub(null);

        User savedUser = userRepository.save(user);

        if (request.getClubId() != null) {
            Club club = clubRepository.findById(request.getClubId())
                    .orElseThrow(() -> new RuntimeException("Club no encontrado con ID: " + request.getClubId()));

            SolicitudClub solicitud = new SolicitudClub();
            solicitud.setUsuario(savedUser);
            solicitud.setClub(club);
            solicitud.setEstado("PENDIENTE");
            solicitud.setMensaje(request.getMensajeSolicitud());
            solicitud.setFechaSolicitud(LocalDateTime.now());

            solicitudClubRepository.save(solicitud);
        }
    }

    public AuthResponse login(LoginRequest request) {
        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())
            );

            User user = userRepository.findByEmail(request.getEmail())
                    .orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado: " + request.getEmail()));

            String token = jwtService.generateToken(user);
            
            return AuthResponse.builder()
                    .token(token)
                    .email(user.getEmail())
                    .nombre(user.getNombre() + " " + user.getApellido())
                    .estado(user.getEstado())
                    .clubId(user.getClub() != null ? user.getClub().getId() : null)
                    .roles(user.getRoles().stream()
                            .map(Role::getNombre)
                            .collect(Collectors.toSet()))
                    .build();

        } catch (BadCredentialsException ex) {
            throw new RuntimeException("Credenciales inválidas: email o contraseña incorrectos", ex);
        } catch (Exception ex) {
            throw new RuntimeException("Error durante el login: " + ex.getMessage(), ex);
        }
    }
}