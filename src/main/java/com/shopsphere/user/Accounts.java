package com.shopsphere.user;

import java.util.Map;

public interface Accounts {
    Map<String, String> register(String email, String password, String name);

    Map<String, String> login(String email, String password);
}
