package creacion_de_usuarios_estudio.service;

import creacion_de_usuarios_estudio.model.User;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class UserService {

    private final List<User> userList = new ArrayList<>(); 

    

    public User create(User incomingUser) {
        User createdUser = new User();
        createdUser.setName(incomingUser.getName());
        createdUser.setEmail(incomingUser.getEmail());
        createdUser.setPassword(incomingUser.getPassword());
        createdUser.setRole(incomingUser.getRole());

        userList.add(createdUser);
        return createdUser;
    }

    public List<User> findAll() {
        return new ArrayList<>(userList);
    }
}
