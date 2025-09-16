package com.codewithmosh.store.controller;

import com.codewithmosh.store.dtos.ChangePassWordDTO;
import com.codewithmosh.store.dtos.RegisterUserDTO;
import com.codewithmosh.store.dtos.UpdateUserDTO;
import com.codewithmosh.store.dtos.UserDTO;
import com.codewithmosh.store.entities.User;
import com.codewithmosh.store.mappers.UserMapper;
import com.codewithmosh.store.repositories.UserRepository;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.util.UriComponents;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.Iterator;
import java.util.List;
import java.util.Set;

@RestController
@RequestMapping("/Users")
public class UserController {
    private final UserRepository userRepository;
    private final UserMapper userMapper;
    public UserController(UserRepository userRepository, UserMapper userMapper) {
        this.userRepository = userRepository;
        this.userMapper = userMapper;
    }

    @GetMapping("")
    //RequestParam chay theo url : RequestParam sort : => tren url phai co ...?sort = ?
    //? o day se tuy vao url => neu ? t2 = name => sort theo name ,...
    //k bat buoc phai la String , co the la int neu can lay so , ten gi thi tren url phai co ten do sau dau ?
    public List<UserDTO> getAlUsers(@RequestParam(required = false,defaultValue = "")
                                        String sort,
                                    @RequestHeader(name = "x-auth-token",required = false) String authToken){
        if (!Set.of("name", "email","id").contains(sort)) {
            sort = "name";
        }
        System.out.println(authToken);
        return userRepository.findAll(Sort.by(sort)).stream(). //lay tung cai trong list
                //ham sort.By(sort) => sort o day la name(id,phone) , vd url la ?sort=name(id,phone,...)
                map(user -> userMapper.toDTO(user)).toList();
    }//map : tu dong map user vao user DTO




    @GetMapping("/{id}")
    public ResponseEntity<UserDTO> getUser(@PathVariable Long id){
      var user = userRepository.findById(id).orElse( null);
      if(user == null){
          return ResponseEntity.notFound().build();
      }
      var userDTO = userMapper.toDTO(user);
      return ResponseEntity.ok(userDTO);
    }

    @PostMapping("")
    public ResponseEntity<UserDTO> createUser(
            @RequestBody RegisterUserDTO registerUserDTO,
            UriComponentsBuilder uriComponentsBuilder)
    {
        var user = userMapper.toEntity(registerUserDTO);
        userRepository.save(user);
        var userDTO = userMapper.toDTO(user);
        var uri = uriComponentsBuilder.path("/Users/{id}").buildAndExpand(userDTO.getId()).toUri();
        return ResponseEntity.created(uri).body(userDTO) ;
    }

    @PutMapping("/{id}")
    public ResponseEntity<UserDTO> updateUser(@PathVariable Long id,
                             @RequestBody UpdateUserDTO updateUserDTO)
    {
        var user = userRepository.findById(id).orElse(null);
        if(user == null){
            return ResponseEntity.notFound().build();
        }
        userMapper.update(updateUserDTO,user);
        userRepository.save(user);
        return ResponseEntity.ok(userMapper.toDTO(user));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteUser(@PathVariable Long id){
        var user = userRepository.findById(id).orElse(null);
        if(user == null){
            return ResponseEntity.notFound().build();
        }
        userRepository.delete(user);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/change-password")
    public ResponseEntity<Void> changePassword(@PathVariable long id,
                                               @RequestBody ChangePassWordDTO changePassWordDTO){
        var user = userRepository.findById(id).orElse(null);
        if(user == null){
            return ResponseEntity.notFound().build();
        }
        System.out.println(user.getPassword());
        if(!user.getPassword().equals(changePassWordDTO.getOldPassword())){
            return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
        }
        user.setPassword(changePassWordDTO.getNewPassword());
        userRepository.save(user);

        return ResponseEntity.noContent().build();
    }

}
