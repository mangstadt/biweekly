package biweekly.property;

import static biweekly.property.PropertySensei.assertCopy;
import static biweekly.property.PropertySensei.assertNothingIsEqual;
import static biweekly.util.TestUtils.assertValidate;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import biweekly.property.BinaryProperty.InputStreamSupplier;
import biweekly.util.Gobble;

/*
 Copyright (c) 2013-2027, Michael Angstadt
 All rights reserved.

 Redistribution and use in source and binary forms, with or without
 modification, are permitted provided that the following conditions are met: 

 1. Redistributions of source code must retain the above copyright notice, this
 list of conditions and the following disclaimer. 
 2. Redistributions in binary form must reproduce the above copyright notice,
 this list of conditions and the following disclaimer in the documentation
 and/or other materials provided with the distribution. 

 THIS SOFTWARE IS PROVIDED BY THE COPYRIGHT HOLDERS AND CONTRIBUTORS "AS IS" AND
 ANY EXPRESS OR IMPLIED WARRANTIES, INCLUDING, BUT NOT LIMITED TO, THE IMPLIED
 WARRANTIES OF MERCHANTABILITY AND FITNESS FOR A PARTICULAR PURPOSE ARE
 DISCLAIMED. IN NO EVENT SHALL THE COPYRIGHT OWNER OR CONTRIBUTORS BE LIABLE FOR
 ANY DIRECT, INDIRECT, INCIDENTAL, SPECIAL, EXEMPLARY, OR CONSEQUENTIAL DAMAGES
 (INCLUDING, BUT NOT LIMITED TO, PROCUREMENT OF SUBSTITUTE GOODS OR SERVICES;
 LOSS OF USE, DATA, OR PROFITS; OR BUSINESS INTERRUPTION) HOWEVER CAUSED AND
 ON ANY THEORY OF LIABILITY, WHETHER IN CONTRACT, STRICT LIABILITY, OR TORT
 (INCLUDING NEGLIGENCE OR OTHERWISE) ARISING IN ANY WAY OUT OF THE USE OF THIS
 SOFTWARE, EVEN IF ADVISED OF THE POSSIBILITY OF SUCH DAMAGE.
 */

/**
 * @author Michael Angstadt
 */
class BinaryPropertyTest {
	@Test
	void constructors(@TempDir Path tempDir) throws Exception {
		BinaryProperty property = new BinaryProperty("data".getBytes());
		assertNull(property.getUri());
		assertArrayEquals("data".getBytes(), property.getData());
		assertNull(property.getDataSupplier());

		InputStreamSupplier dataSupplier = () -> new ByteArrayInputStream("data".getBytes());
		property = new BinaryProperty(dataSupplier);
		assertNull(property.getUri());
		assertNull(property.getData());
		assertEquals(dataSupplier, property.getDataSupplier());

		property = new BinaryProperty("uri");
		assertEquals("uri", property.getUri());
		assertNull(property.getData());
		assertNull(property.getDataSupplier());

		Path file = tempDir.resolve("file.txt");
		Files.write(file, "data".getBytes());
		property = new BinaryProperty(file);
		assertNull(property.getUri());
		assertNull(property.getData());
		InputStream in = property.getDataSupplier().get();
		assertEquals("data", new Gobble(in).asString());
	}

	@Test
	void set_value() {
		BinaryProperty property = new BinaryProperty("data".getBytes());

		property.setUri("uri");
		assertEquals("uri", property.getUri());
		assertNull(property.getData());
		assertNull(property.getDataSupplier());

		property.setData("data".getBytes());
		assertNull(property.getUri());
		assertArrayEquals("data".getBytes(), property.getData());
		assertNull(property.getDataSupplier());

		InputStreamSupplier dataSupplier = () -> new ByteArrayInputStream("data".getBytes());
		property.setDataSupplier(dataSupplier);
		assertNull(property.getUri());
		assertNull(property.getData());
		assertEquals(dataSupplier, property.getDataSupplier());

		property.setUri("uri");
		assertEquals("uri", property.getUri());
		assertNull(property.getData());
		assertNull(property.getDataSupplier());
	}

	@Test
	void validate() {
		BinaryProperty attach = new BinaryProperty((byte[]) null);
		assertValidate(attach).run(26);

		attach = new BinaryProperty("");
		assertValidate(attach).run();

		attach = new BinaryProperty(new byte[0]);
		assertValidate(attach).run();

		attach = new BinaryProperty(() -> null);
		assertValidate(attach).run();
	}

	@Test
	void toStringValues() {
		BinaryProperty property = new BinaryProperty((String) null);
		assertFalse(property.toStringValues().isEmpty());

		property = new BinaryProperty("uri");
		assertFalse(property.toStringValues().isEmpty());

		property = new BinaryProperty("data".getBytes());
		assertFalse(property.toStringValues().isEmpty());

		property = new BinaryProperty(() -> null);
		assertFalse(property.toStringValues().isEmpty());
	}

	@Test
	void copy() {
		BinaryProperty original = new BinaryProperty("uri");
		assertCopy(original);

		original = new BinaryProperty("data".getBytes());
		assertCopy(original).notSame("getData");

		original = new BinaryProperty(() -> null);
		assertCopy(original);
	}

	@Test
	void equals() {
		List<ICalProperty> properties = new ArrayList<>();

		BinaryProperty property = new BinaryProperty((String) null);
		properties.add(property);

		property = new BinaryProperty("uri");
		properties.add(property);

		property = new BinaryProperty("uri2");
		properties.add(property);

		property = new BinaryProperty("data".getBytes());
		properties.add(property);

		property = new BinaryProperty("data2".getBytes());
		properties.add(property);

		property = new BinaryProperty(() -> null);
		properties.add(property);

		assertNothingIsEqual(properties);
	}
}
