package creacion_de_usuarios_estudio.service;

import creacion_de_usuarios_estudio.model.User;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class UserService {

    private final List<User> users = new ArrayList<>();

    public User create(User user) {
        User created = new User();
        created.setName(user.getName());
        created.setEmail(user.getEmail());
        created.setPassword(user.getPassword());
        created.setRole(user.getRole());

        users.add(created);
        return created;
    }

    public List<User> findAll() {
        return new ArrayList<>(users);
    }
}
