package biweekly.util;

import java.time.Duration;
import java.time.format.DateTimeParseException;
import java.util.Date;
import java.util.Objects;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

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
 * <p>
 * Represents a period of time (for example, "2 hours and 30 minutes").
 * </p>
 * <p>
 * Java's native {@link Duration} class does not support some iCal-specific
 * features:
 * </p>
 * <ul>
 * <li>Supports iCal week values (e.g. "P1W").</li>
 * <li>Preserves days on write (e.g. "P1D" vs "PT24H").</li>
 * <li>Includes a zero-minute if the hour and second are non-zero (e.g.
 * "PT5H0M30S" vs "PT5H30S").</li>
 * <li>Positions the negative sign in front of the entire value (e.g. "-PT1H30M"
 * vs "PT-1H-30M").</li>
 * </ul>
 * <p>
 * <b>Examples:</b>
 * </p>
 * 
 * <pre class="brush:java">
 * assertEquals("P1W", ICalDuration.ofWeeks(1).toString());
 * assertEquals("P7D", ICalDuration.ofDaysWithTime(Duration.ofDays(7)).toString());
 * assertEquals("PT168H", ICalDuration.ofTime(Duration.ofDays(7)).toString());
 * </pre>
 * 
 * @author Michael Angstadt
 */
public class ICalDuration {
	private static final Pattern WEEK_DURATION_REGEX = Pattern.compile("([-+]?)P(\\d+)W", Pattern.CASE_INSENSITIVE);
	private static final Pattern DAY_DURATION_REGEX = Pattern.compile("(\\d+)D", Pattern.CASE_INSENSITIVE);

	private final boolean negative;
	private final int weeks;
	private final int days;
	private final Duration time;
	private final Duration full;

	private ICalDuration(int weeks, int days, Duration time) {
		negative = weeks < 0 || days < 0 || time.isNegative();

		this.weeks = Math.abs(weeks);
		this.days = Math.abs(days);
		this.time = time.abs();

		Duration full = Duration.ofDays(this.weeks * 7 + this.days).plus(this.time);
		this.full = negative ? full.negated() : full;
	}

	/**
	 * <p>
	 * Obtains a duration representing a number of standard 7 day weeks.
	 * </p>
	 * <p>
	 * When this method is used, the number of weeks will be included in the
	 * duration string (e.g. "P1W").
	 * </p>
	 * @param weeks the number of weeks, positive or negative
	 * @return the iCal duration
	 */
	public static ICalDuration ofWeeks(int weeks) {
		return new ICalDuration(weeks, 0, Duration.ZERO);
	}

	/**
	 * <p>
	 * Obtains a duration representing a number of standard 24 hour days, plus
	 * any leftover hours, minutes, and seconds.
	 * </p>
	 * <p>
	 * When this method is used, the number of days will be shown in the
	 * duration string, along with any remaining hours, minutes, and seconds
	 * (e.g. "P1DT5H").
	 * </p>
	 * @param duration the duration
	 * @return the iCal duration
	 */
	public static ICalDuration ofDaysWithTime(Duration duration) {
		long days = duration.toDays();
		Duration time = duration.minusDays(days);
		return new ICalDuration(0, (int) days, time);
	}

	/**
	 * <p>
	 * Obtains a duration representing a number of hours, minutes, and seconds.
	 * </p>
	 * <p>
	 * When this method is used, days are represented as 24 hours in the
	 * duration string (e.g. "PT48H").
	 * </p>
	 * @param time the time duration
	 * @return the iCal duration
	 */
	public static ICalDuration ofTime(Duration time) {
		return new ICalDuration(0, 0, time);
	}

	/**
	 * Creates a duration using {@link ofTime} or returns null if the
	 * value is null.
	 * @param value the duration value (can be null)
	 * @return the ical duration or null
	 */
	public static ICalDuration ofTimeOrNull(Duration value) {
		return (value == null) ? null : ofTime(value);
	}

	/**
	 * <p>
	 * Parses an iCal duration string.
	 * </p>
	 * <p>
	 * Unlike {@link Duration#parse}, this method accepts the iCal "week"
	 * duration format (e.g. "P2W").
	 * </p>
	 * @param str the duration string (e.g. "PT1H30M" or "P2W")
	 * @return the parsed duration
	 * @throws DateTimeParseException if the string cannot be parsed
	 */
	public static ICalDuration parse(String str) {
		/*
		 * ICal does not support mixing weeks with other time values. For
		 * example, "P1W2D" is invalid.
		 */
		Matcher m = WEEK_DURATION_REGEX.matcher(str);
		if (m.matches()) {
			int negation = "-".equals(m.group(1)) ? -1 : 1;
			int weeks = Integer.parseInt(m.group(2)) * negation;
			return ofWeeks(weeks);
		}

		Duration time = Duration.parse(str);

		m = DAY_DURATION_REGEX.matcher(str);
		int days = 0;
		if (m.find()) {
			days = Integer.parseInt(m.group(1));
			if (time.isNegative()) {
				days *= -1;
			}
			time = time.minusDays(days);
		}

		return new ICalDuration(0, days, time);
	}

	/**
	 * Gets the number of weeks in this duration which will be explicitly
	 * displayed in the duration string.
	 * @return the number of weeks
	 */
	public int getWeeks() {
		return weeks * (negative ? -1 : 1);
	}

	/**
	 * Gets the number of days in this duration which will be explicitly
	 * displayed in the duration string.
	 * @return the number of days
	 */
	public int getDays() {
		return days * (negative ? -1 : 1);
	}

	/**
	 * Gets the time portion of this duration which is displayed after the
	 * 'T' in the duration string. This may exceed 1 day or 1 week.
	 * @return the time portion
	 */
	public Duration getTime() {
		return negative ? time.negated() : time;
	}

	/**
	 * Gets the full duration value of this object, including weeks, days,
	 * hours, minutes, and seconds.
	 * @return the full duration
	 */
	public Duration toDuration() {
		return full;
	}

	/**
	 * Adds this duration to the given date.
	 * @param date the date
	 * @return the resultant date
	 */
	public Date add(Date date) {
		return new Date(date.getTime() + full.toMillis());
	}

	/**
	 * <p>
	 * Formats the duration as a string.
	 * </p>
	 * <p>
	 * This method differs from {@link Duration#toString} in the following ways:
	 * </p>
	 * <ul>
	 * <li>Supports iCal week values (e.g. "P1W").</li>
	 * <li>Preserves days (e.g. "P1D" vs "PT24H").</li>
	 * <li>Includes a zero-minute if the hour and second are non-zero (e.g.
	 * "PT5H0M30S" vs "PT5H30S").</li>
	 * <li>Positions negative sign in front of the entire value (e.g. "-PT1H30M"
	 * vs "PT-1H-30M").</li>
	 * </ul>
	 * @return the duration string (e.g. "P1W" or "P15DT5H0M20S" or "-PT15M")
	 */
	@Override
	public String toString() {
		if (weeks == 0 && days == 0 && time.getSeconds() == 0) {
			return "PT0S";
		}

		StringBuilder sb = new StringBuilder();
		if (negative) {
			sb.append('-');
		}
		sb.append('P');

		if (weeks > 0) {
			sb.append(weeks).append("W").toString();
		}

		if (days > 0) {
			sb.append(days).append("D").toString();
		}

		long totalSeconds = time.getSeconds();
		if (totalSeconds > 0) {
			long hours = totalSeconds / 60 / 60;
			long minutes = (totalSeconds / 60) % 60;
			long seconds = totalSeconds % 60;

			if (hours > 0 || minutes > 0 || seconds > 0) {
				sb.append('T');

				if (hours > 0) {
					sb.append(hours).append('H');
				}

				//minutes are required if there are both hours and seconds
				if (minutes > 0 || (hours > 0 && seconds > 0)) {
					sb.append(minutes).append('M');
				}

				if (seconds > 0) {
					sb.append(seconds).append('S');
				}
			}
		}

		return sb.toString();
	}

	@Override
	public int hashCode() {
		return Objects.hash(Integer.valueOf(days), Boolean.valueOf(negative), time, Integer.valueOf(weeks));
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj) return true;
		if (obj == null) return false;
		if (getClass() != obj.getClass()) return false;
		ICalDuration other = (ICalDuration) obj;
		return days == other.days && negative == other.negative && Objects.equals(time, other.time) && weeks == other.weeks;
	}
}
