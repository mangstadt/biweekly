package biweekly.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

/*
 Copyright (c) 2013-2026, Michael Angstadt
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
class MailtoUriTest {
	@Test
	void constructor() {
		MailtoUri uri = new MailtoUri("johndoe@email.com");
		assertEquals("johndoe@email.com", uri.getContent());
	}

	@Test
	void parse() {
		MailtoUri expected = new MailtoUri("johndoe@email.com");
		MailtoUri actual = MailtoUri.parse("mailto:johndoe@email.com");
		assertEquals(expected, actual);
	}

	@Test
	void parse_scheme_case_insensitive() {
		MailtoUri expected = new MailtoUri("johndoe@email.com");
		MailtoUri actual = MailtoUri.parse("Mailto:johndoe@email.com");
		assertEquals(expected, actual);
	}

	@Test
	void parse_not_a_uri() {
		assertThrows(IllegalArgumentException.class, () -> MailtoUri.parse("not-valid"));
	}

	@Test
	void parse_wrong_scheme() {
		assertThrows(IllegalArgumentException.class, () -> MailtoUri.parse("http://www.google.com"));
	}

	@Test
	void toString_() {
		MailtoUri uri = new MailtoUri("johndoe@email.com");
		assertEquals("mailto:johndoe@email.com", uri.toString());
	}
}
