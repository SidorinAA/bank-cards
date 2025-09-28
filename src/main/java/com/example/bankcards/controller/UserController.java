package com.example.bankcards.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.example.bankcards.dto.PageResponse;
import com.example.bankcards.dto.UserDto;
import com.example.bankcards.entity.model.UserFilterModel;
import com.example.bankcards.mapper.UserMapper;
import com.example.bankcards.service.UserService;

@RestController
@RequestMapping(value = "/api/v1/user/")
@RequiredArgsConstructor
@Tag(name = "User", description = "Управление пользователями системы (только админ)")
public class UserController {

    private final UserService userService;
    private final UserMapper userMapper;


    @GetMapping(value = "{id}")
    @Operation(summary = "Поиск пользователя по id", description = "Поиск пользователя")
    public ResponseEntity<UserDto> findById(@PathVariable Long id){
        UserDto userDto = userService.findById(id);

        if(userDto == null){
            return new ResponseEntity<>(HttpStatus.NO_CONTENT);
        }

        return new ResponseEntity<>(userDto, HttpStatus.OK);
    }

    @PostMapping("/filter")
    @Operation(summary = "Фильтрация пользователя", description = "Фильтрация пользователя динамически добавляя условия для фильтра")
    public ResponseEntity<PageResponse<UserDto>> filter(@RequestBody UserFilterModel filterModel) {
        var page = userService.filter(filterModel);

        return ResponseEntity.ok(new PageResponse<>(
                page.getTotalElements(),
                page.getTotalPages(),
                userMapper.toDtoSet(page.getContent())
        ));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Обновление данных о пользователе", description = "Изменение данных")
    public ResponseEntity<UserDto> update(@PathVariable Long id, @RequestBody UserDto userDto){
        return new ResponseEntity<>(userService.update(id, userDto), HttpStatus.OK);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Удаление пользователя из системы", description = "Удаление данных")
    public ResponseEntity<Void> delete(@PathVariable Long id){
        userService.delete(id);
        return new ResponseEntity<>(HttpStatus.OK);
    }

}
