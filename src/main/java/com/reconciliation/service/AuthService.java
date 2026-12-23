package com.reconciliation.service;
import com.reconciliation.entity.*;
import com.reconciliation.repository.*;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
@Service
public class AuthService {
    private final UserRepository users;
    private final AuditRepository audits;
    private final PasswordEncoder encoder;
    public AuthService(UserRepository users, AuditRepository audits, PasswordEncoder encoder) {
        this.users = users;
        this.audits = audits;
        this.encoder = encoder;
    }
    @Transactional
    public void register(String username, String password) {
        String name = username.strip().toLowerCase(Locale.ROOT);
        if (!name.matches("[a-z0-9_]{3,50}"))
            throw new IllegalArgumentException("Username: 3 to 50 letters, digits or underscores.");
        if (password.length() < 8 || password.getBytes(StandardCharsets.UTF_8).length > 72)
            throw new IllegalArgumentException("Password: at least 8 characters and at most 72 bytes.");
        if (users.findByUsername(name).isPresent())
            throw new IllegalArgumentException("That username is taken.");
        AppUser user = new AppUser();
        user.username = name;
        user.passwordHash = encoder.encode(password);
        users.save(user);
        log(name, "REGISTER");
    }
    public void log(String username, String action) {
        AuditLog entry = new AuditLog();
        entry.user = users.findByUsername(username).orElseThrow();
        entry.action = action;
        audits.save(entry);
    }
}
