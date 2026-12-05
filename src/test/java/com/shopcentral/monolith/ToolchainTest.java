package com.shopcentral.monolith;

import org.junit.jupiter.api.Test;

import java.io.DataInputStream;
import java.io.IOException;
import java.io.InputStream;

import static org.assertj.core.api.Assertions.assertThat;

/** Lab 2: the build uses the JDK and the Java level the POM says it does. */
class ToolchainTest {

    @Test
    void runsOnJava17OrNewer() {
        assertThat(Runtime.version().feature()).isGreaterThanOrEqualTo(17);
    }

    @Test
    void compilesClassFilesForJava17() throws IOException {
        // Every .class file starts with 0xCAFEBABE, a minor version and a major version. Java 17 is major 61.
        try (InputStream in = ShopCentralApplication.class.getResourceAsStream("ShopCentralApplication.class");
             DataInputStream classFile = new DataInputStream(in)) {
            int magic = classFile.readInt();
            classFile.readUnsignedShort();
            int major = classFile.readUnsignedShort();

            assertThat(magic).isEqualTo(0xCAFEBABE);
            assertThat(major).as("class-file major version (61 = Java 17)").isEqualTo(61);
        }
    }
}
