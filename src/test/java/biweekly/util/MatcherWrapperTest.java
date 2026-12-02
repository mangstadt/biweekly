package biweekly.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.junit.jupiter.api.Test;

/*
 Copyright (c) 2013-2024, Michael Angstadt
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
class MatcherWrapperTest {
	@Test
	void does_not_match() {
		Pattern p = Pattern.compile("\\d+");
		Matcher m = p.matcher("a");
		assertThrows(IllegalArgumentException.class, () -> new MatcherWrapper(m, IllegalArgumentException::new));
	}

	@Test
	void parseIntOrZero() {
		Pattern p = Pattern.compile("(\\d+)([a-z]+)(!)?");
		Matcher m = p.matcher("1a");
		MatcherWrapper wrapper = new MatcherWrapper(m, IllegalArgumentException::new);

		assertEquals(1, wrapper.parseIntOrZero(1));
		assertThrows(NumberFormatException.class, () -> wrapper.parseIntOrZero(2));
		assertEquals(0, wrapper.parseIntOrZero(3));
	}

	@Test
	void parseDoubleOrZero() {
		Pattern p = Pattern.compile("(\\d+\\.\\d+)([a-z]+)(!)?");
		Matcher m = p.matcher("1.1a");
		MatcherWrapper wrapper = new MatcherWrapper(m, IllegalArgumentException::new);

		assertEquals(1.1, wrapper.parseDoubleOrZero(1), 0.1);
		assertThrows(NumberFormatException.class, () -> wrapper.parseDoubleOrZero(2));
		assertEquals(0.0, wrapper.parseDoubleOrZero(3));
	}

	@Test
	void group() {
		Pattern p = Pattern.compile("(\\d+)([a-z]+)(!)?");
		Matcher m = p.matcher("1a");
		MatcherWrapper wrapper = new MatcherWrapper(m, IllegalArgumentException::new);

		assertEquals("1", wrapper.group(1));
		assertEquals("a", wrapper.group(2));
		assertNull(wrapper.group(3));
	}
}
