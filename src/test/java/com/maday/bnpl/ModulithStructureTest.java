package com.maday.bnpl;

import org.junit.jupiter.api.Test;
import org.springframework.modulith.core.ApplicationModules;

public class ModulithStructureTest {

    @Test
    void verifyModules() {
        ApplicationModules.of(Application.class)
                .verify();
    }
}
