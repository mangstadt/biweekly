package biweekly.util;

import java.util.function.Supplier;
import java.util.regex.Matcher;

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
 * Wraps a regex {@link Matcher} object, providing utility methods.
 * @author Michael Angstadt
 */
public class MatcherWrapper {
	protected final Matcher matcher;

	/**
	 * @param matcher the matcher
	 * @param ex the exception to throw if the regex pattern does not match
	 * @throws RuntimeException if the matcher cannot find a match
	 */
	public MatcherWrapper(Matcher matcher, Supplier<? extends RuntimeException> ex) {
		if (!matcher.find()) {
			throw ex.get();
		}

		this.matcher = matcher;
	}

	/**
	 * Parses the given group as an integer.
	 * @param group the group number
	 * @return the parsed value or 0 if the group was optional and does not have
	 * a value
	 * @throws NumberFormatException if the group can't be parsed as an integer
	 */
	protected int parseIntOrZero(int group) {
		String s = group(group);
		return (s == null) ? 0 : Integer.parseInt(s);
	}

	/**
	 * Parses the given group as a double.
	 * @param group the group number
	 * @return the parsed value or 0 if the group was optional and does not have
	 * a value
	 * @throws NumberFormatException if the group can't be parsed as a double
	 */
	protected double parseDoubleOrZero(int group) {
		String s = matcher.group(group);
		return (s == null) ? 0.0 : Double.parseDouble(s);
	}

	/**
	 * Calls {@link Matcher#group(int)}.
	 * @param group the group number
	 * @return the group
	 */
	protected String group(int group) {
		return matcher.group(group);
	}
}
