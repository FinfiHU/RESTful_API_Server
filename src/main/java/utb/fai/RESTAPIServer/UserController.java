package utb.fai.RESTAPIServer;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/users")
public class UserController {

    private final UserRepository repository;

    public UserController(UserRepository repository) {
        this.repository = repository;
    }

    @GetMapping
    public List<MyUser> getUsers() {
        return repository.findAll();
    }

    @GetMapping("/search")
    public List<MyUser> searchUsers(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String email,
            @RequestParam(required = false) String phoneNumber) {
        return repository.search(normalizeOptional(name), normalizeOptional(email),
                normalizeOptional(phoneNumber));
    }

    @GetMapping("/{id}")
    public ResponseEntity<MyUser> getUser(@PathVariable Long id) {
        return repository.findById(id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND).build());
    }

    @PostMapping
    public ResponseEntity<MyUser> createUser(@RequestBody MyUser user) {
        if (user == null || !user.isUserDataValid()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
        user.setId(null);
        return ResponseEntity.status(HttpStatus.CREATED).body(repository.save(user));
    }

    @PutMapping("/{id}")
    public ResponseEntity<MyUser> updateUser(@PathVariable Long id, @RequestBody MyUser update) {
        Optional<MyUser> existing = repository.findById(id);
        if (existing.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
        if (update == null || !update.isUserDataValid()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }

        MyUser user = existing.get();
        user.setName(update.getName());
        user.setEmail(update.getEmail());
        user.setPhoneNumber(update.getPhoneNumber());
        return ResponseEntity.ok(repository.save(user));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<MyUser> deleteUser(@PathVariable Long id) {
        Optional<MyUser> existing = repository.findById(id);
        if (existing.isEmpty()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
        MyUser deleted = existing.get();
        repository.delete(deleted);
        return ResponseEntity.ok(deleted);
    }

    @DeleteMapping
    public ResponseEntity<List<MyUser>> deleteAllUsers() {
        try {
            repository.deleteAll();
            return ResponseEntity.ok(Collections.emptyList());
        } catch (RuntimeException ex) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }

    private String normalizeOptional(String value) {
        return value == null || value.isBlank() ? null : value;
    }
}
