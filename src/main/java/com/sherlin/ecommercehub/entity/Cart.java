package com.sherlin.ecommercehub.entity;

import jakarta.persistence.*;

@Entity
@Table(name="carts")
public class Cart {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch=FetchType.LAZY,optional = false)
    @JoinColumn(name="user_id",nullable=false,unique=true)
    private User user;

    protected Cart(){

    }

    public Cart(User user){
        this.user=user;
    }
    public Long getId() {
        return id;
    }

    public User getUser() {
        return user;
    }

}
