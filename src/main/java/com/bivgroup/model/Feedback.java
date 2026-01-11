package com.bivgroup.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "feedbacks")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Feedback {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    //todo: тут бы лучше сделать связь с таблицей пользователей/авторов
    @Column(name = "USER_EMAIL")
    private String userEmail;

    @Column(name = "MESSAGE")
    private String message;

    //todo: добавить enum в качестве типа категории
    @Column(name = "CATEGORY")
    private String category;

    //todo: имеет смысл давать выставлять рейтинг дробными числами(хотя бы с десятыми)
    @Column(name = "RATING")
    private Integer rating;

    @Column(name = "URGENT")
    private Boolean urgent;

    @Column(name = "DATE_CREATED")
    private LocalDateTime dateCreated = LocalDateTime.now();

    //todo: добавить enum в качестве типа статуса/состояния
    @Column(name = "STATUS")
    private String status = "NEW";
}
