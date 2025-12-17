package com.voting.model.voting;

import java.util.UUID;

public class IdGenerator {

    public static String generateUniqueId() {

        return UUID.randomUUID().toString();
    }
}