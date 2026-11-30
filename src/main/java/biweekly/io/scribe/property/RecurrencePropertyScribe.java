package biweekly.io.scribe.property;

import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.IntStream;

import com.github.mangstadt.vinnie.LaciToken;
import com.github.mangstadt.vinnie.io.VObjectPropertyValues;

import biweekly.ICalDataType;
import biweekly.ICalVersion;
import biweekly.component.ICalComponent;
import biweekly.io.CannotParseException;
import biweekly.io.DataModelConversionException;
import biweekly.io.ParseContext;
import biweekly.io.ParseWarning;
import biweekly.io.TimezoneInfo;
import biweekly.io.WriteContext;
import biweekly.io.json.JCalValue;
import biweekly.io.xml.XCalElement;
import biweekly.io.xml.XCalNamespaceContext;
import biweekly.parameter.ICalParameters;
import biweekly.property.DateStart;
import biweekly.property.ICalProperty;
import biweekly.property.RawProperty;
import biweekly.property.RecurrenceProperty;
import biweekly.util.DayOfWeek;
import biweekly.util.Frequency;
import biweekly.util.ICalDate;
import biweekly.util.ListMultimap;
import biweekly.util.Recurrence;
import biweekly.util.XmlUtils;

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
 * Marshals properties whose values are {@link Recurrence}.
 * @param <T> the property class
 * @author Michael Angstadt
 */
public abstract class RecurrencePropertyScribe<T extends RecurrenceProperty> extends ICalPropertyScribe<T> {
	private static final LaciToken FREQ = new LaciToken("FREQ");
	private static final LaciToken UNTIL = new LaciToken("UNTIL");
	private static final LaciToken COUNT = new LaciToken("COUNT");
	private static final LaciToken INTERVAL = new LaciToken("INTERVAL");
	private static final LaciToken BYSECOND = new LaciToken("BYSECOND");
	private static final LaciToken BYMINUTE = new LaciToken("BYMINUTE");
	private static final LaciToken BYHOUR = new LaciToken("BYHOUR");
	private static final LaciToken BYDAY = new LaciToken("BYDAY");
	private static final LaciToken BYMONTHDAY = new LaciToken("BYMONTHDAY");
	private static final LaciToken BYYEARDAY = new LaciToken("BYYEARDAY");
	private static final LaciToken BYWEEKNO = new LaciToken("BYWEEKNO");
	private static final LaciToken BYMONTH = new LaciToken("BYMONTH");
	private static final LaciToken BYSETPOS = new LaciToken("BYSETPOS");
	private static final LaciToken WKST = new LaciToken("WKST");

	protected RecurrencePropertyScribe(Class<T> clazz, String propertyName) {
		super(clazz, propertyName);
	}

	@Override
	protected ICalDataType _defaultDataType(ICalVersion version) {
		return ICalDataType.RECUR;
	}

	@Override
	protected String _writeText(T property, WriteContext context) {
		//null value
		Recurrence recur = property.getValue();
		if (recur == null) {
			return "";
		}

		switch (context.getVersion()) {
		case V1_0:
			return writeTextV1(property, context);
		default:
			return writeTextV2(property, context);
		}
	}

	private String writeTextV1(T property, WriteContext context) {
		return new RecurrenceWriterV1(property, context).write();
	}

	private String writeTextV2(T property, WriteContext context) {
		ListMultimap<LaciToken, Object> components = buildComponents(property, context, false);
		return VObjectPropertyValues.writeMultimap(components.getMap());
	}

	@Override
	protected T _parseText(String value, ICalDataType dataType, ICalParameters parameters, ParseContext context) {
		if (value.isEmpty()) {
			return newInstance(new Recurrence.Builder((Frequency) null).build());
		}

		switch (context.getVersion()) {
		case V1_0:
			return parseTextV1(value, dataType, parameters, context);
		default:
			return parseTextV2(value, parameters, context);
		}
	}

	/**
	 * @param value the property value
	 * @param dataType the property data type
	 * @param parameters the property parameters
	 * @param context the parse context
	 * @return the parsed property
	 * @throws DataModelConversionException if the property contains multiple
	 * RRULE values
	 */
	private T parseTextV1(String value, ICalDataType dataType, ICalParameters parameters, ParseContext context) {
		RecurrenceParserV1 parser = new RecurrenceParserV1(context);

		List<String> rrules = RecurrenceParserV1.splitPropertyValue(value);
		if (rrules.size() == 1) {
			Recurrence recur = parser.parse(value);
			return newInstance(recur, context, parameters);
		}

		/*
		 * Version 1.0 allows multiple RRULE values to be defined inside of the
		 * same property. If there are multiple values, parse them and throw a
		 * DataModelConversionException.
		 */
		DataModelConversionException conversionException = new DataModelConversionException(null);
		List<ICalProperty> convertedProperties = conversionException.getProperties();
		rrules.stream().map(rrule -> {
			try {
				Recurrence recur = parser.parse(rrule);
				return newInstance(recur, context, parameters);
			} catch (CannotParseException e) {
				//@formatter:off
				context.getWarnings().add(new ParseWarning.Builder(context)
					.message(e)
					.build()
				);
				//@formatter:on

				ICalProperty property = new RawProperty(getPropertyName(context.getVersion()), dataType, rrule);
				property.setParameters(new ICalParameters(parameters));
				return property;
			}
		}).forEach(convertedProperties::add);

		throw conversionException;
	}

	private T parseTextV2(String value, ICalParameters parameters, ParseContext context) {
		Recurrence.Builder builder = new Recurrence.Builder((Frequency) null);
		ListMultimap<LaciToken, String> rules = new ListMultimap<>(VObjectPropertyValues.parseMultimap(value));

		parseFreq(rules, builder, context);
		parseUntil(rules, builder, context);
		parseCount(rules, builder, context);
		parseInterval(rules, builder, context);
		parseBySecond(rules, builder, context);
		parseByMinute(rules, builder, context);
		parseByHour(rules, builder, context);
		parseByDay(rules, builder, context);
		parseByMonthDay(rules, builder, context);
		parseByYearDay(rules, builder, context);
		parseByWeekNo(rules, builder, context);
		parseByMonth(rules, builder, context);
		parseBySetPos(rules, builder, context);
		parseWkst(rules, builder, context);
		parseXRules(rules, builder); //must be called last

		return newInstance(builder.build(), context, parameters);
	}

	@Override
	protected void _writeXml(T property, XCalElement element, WriteContext context) {
		XCalElement recurElement = element.append(dataType(property, null));

		Recurrence recur = property.getValue();
		if (recur == null) {
			return;
		}

		ListMultimap<LaciToken, Object> components = buildComponents(property, context, true);
		components.getMap().forEach((name, values) -> {
			String elementName = name.toLowerCase();
			values.stream().map(Object::toString).forEach(value -> recurElement.append(elementName, value));
		});
	}

	@Override
	protected T _parseXml(XCalElement element, ICalParameters parameters, ParseContext context) {
		ICalDataType dataType = defaultDataType(context.getVersion());
		XCalElement value = element.child(dataType);
		if (value == null) {
			throw missingXmlElements(dataType);
		}

		ListMultimap<LaciToken, String> rules = new ListMultimap<>();

		XmlUtils.children(value.getElement(), XCalNamespaceContext.XCAL_NS).forEach(child -> {
			LaciToken name = new LaciToken(child.getLocalName());
			String text = child.getTextContent();
			rules.put(name, text);
		});

		Recurrence.Builder builder = new Recurrence.Builder((Frequency) null);

		parseFreq(rules, builder, context);
		parseUntil(rules, builder, context);
		parseCount(rules, builder, context);
		parseInterval(rules, builder, context);
		parseBySecond(rules, builder, context);
		parseByMinute(rules, builder, context);
		parseByHour(rules, builder, context);
		parseByDay(rules, builder, context);
		parseByMonthDay(rules, builder, context);
		parseByYearDay(rules, builder, context);
		parseByWeekNo(rules, builder, context);
		parseByMonth(rules, builder, context);
		parseBySetPos(rules, builder, context);
		parseWkst(rules, builder, context);
		parseXRules(rules, builder); //must be called last

		T property = newInstance(builder.build());

		ICalDate until = property.getValue().getUntil();
		if (until != null) {
			context.addDate(until, property, parameters);
		}

		return property;
	}

	@Override
	protected JCalValue _writeJson(T property, WriteContext context) {
		Recurrence recur = property.getValue();
		if (recur == null) {
			return JCalValue.object(new ListMultimap<>(0));
		}

		ListMultimap<LaciToken, Object> components = buildComponents(property, context, true);

		//lower-case all the keys
		ListMultimap<String, Object> object = new ListMultimap<>(components.keySet().size());
		for (Map.Entry<LaciToken, List<Object>> entry : components) {
			String key = entry.getKey().toLowerCase();
			object.putAll(key, entry.getValue());
		}

		return JCalValue.object(object);
	}

	@Override
	protected T _parseJson(JCalValue value, ICalDataType dataType, ICalParameters parameters, ParseContext context) {
		Recurrence.Builder builder = new Recurrence.Builder((Frequency) null);
		ListMultimap<LaciToken, String> rules = value.asObject();

		parseFreq(rules, builder, context);
		parseUntil(rules, builder, context);
		parseCount(rules, builder, context);
		parseInterval(rules, builder, context);
		parseBySecond(rules, builder, context);
		parseByMinute(rules, builder, context);
		parseByHour(rules, builder, context);
		parseByDay(rules, builder, context);
		parseByMonthDay(rules, builder, context);
		parseByYearDay(rules, builder, context);
		parseByWeekNo(rules, builder, context);
		parseByMonth(rules, builder, context);
		parseBySetPos(rules, builder, context);
		parseWkst(rules, builder, context);
		parseXRules(rules, builder); //must be called last

		T property = newInstance(builder.build());

		ICalDate until = property.getValue().getUntil();
		if (until != null) {
			context.addDate(until, property, parameters);
		}

		return property;
	}

	/**
	 * Creates a new instance of the recurrence property.
	 * @param recur the recurrence value
	 * @return the new instance
	 */
	protected abstract T newInstance(Recurrence recur);

	private T newInstance(Recurrence recur, ParseContext context, ICalParameters parameters) {
		T property = newInstance(recur);

		if (recur.getUntil() != null) {
			context.addDate(recur.getUntil(), property, parameters);
		}

		return property;
	}

	private void parseFreq(ListMultimap<LaciToken, String> rules, Recurrence.Builder builder, ParseContext context) {
		parseFirst(rules, FREQ, value -> {
			value = value.toUpperCase(Locale.ROOT);
			try {
				builder.frequency(Frequency.valueOf(value));
			} catch (IllegalArgumentException e) {
				context.addWarning(7, FREQ, value);
			}
		});
	}

	private void parseUntil(ListMultimap<LaciToken, String> rules, Recurrence.Builder builder, ParseContext context) {
		parseFirst(rules, UNTIL, value -> {
			try {
				builder.until(date(value).parse());
			} catch (IllegalArgumentException e) {
				context.addWarning(7, UNTIL, value);
			}
		});
	}

	private void parseCount(ListMultimap<LaciToken, String> rules, Recurrence.Builder builder, ParseContext context) {
		parseFirst(rules, COUNT, value -> {
			try {
				builder.count(Integer.valueOf(value));
			} catch (NumberFormatException e) {
				context.addWarning(7, COUNT, value);
			}
		});
	}

	private void parseInterval(ListMultimap<LaciToken, String> rules, Recurrence.Builder builder, ParseContext context) {
		parseFirst(rules, INTERVAL, value -> {
			try {
				builder.interval(Integer.valueOf(value));
			} catch (NumberFormatException e) {
				context.addWarning(7, INTERVAL, value);
			}
		});
	}

	private void parseBySecond(ListMultimap<LaciToken, String> rules, Recurrence.Builder builder, ParseContext context) {
		parseIntegerList(BYSECOND, rules, context, builder::bySecond);
	}

	private void parseByMinute(ListMultimap<LaciToken, String> rules, Recurrence.Builder builder, ParseContext context) {
		parseIntegerList(BYMINUTE, rules, context, builder::byMinute);
	}

	private void parseByHour(ListMultimap<LaciToken, String> rules, Recurrence.Builder builder, ParseContext context) {
		parseIntegerList(BYHOUR, rules, context, builder::byHour);
	}

	private void parseByDay(ListMultimap<LaciToken, String> rules, Recurrence.Builder builder, ParseContext context) {
		for (String value : rules.removeAll(BYDAY)) {
			//@formatter:off
			int dayStartIndex = IntStream.range(0, value.length())
				.filter(i -> !isNumeric(i, value))
			.findFirst().orElse(0);
			//@formatter:on

			String dayStr = value.substring(dayStartIndex);
			DayOfWeek day = DayOfWeek.valueOfAbbr(dayStr);
			if (day == null) {
				context.addWarning(7, BYDAY, value);
				continue;
			}

			Integer prefix = (dayStartIndex == 0) ? null : Integer.parseInt(value.substring(0, dayStartIndex));

			builder.byDay(prefix, day);
		}
	}

	private boolean isNumeric(int index, String s) {
		char c = s.charAt(index);

		/*
		 * If the string starts with +/-, and the next character is NOT a
		 * number, then do not treat the +/- character as part of a number.
		 */
		boolean startsWithSign = (index == 0 && (c == '+' || c == '-'));
		if (startsWithSign) {
			int nextIndex = index + 1;
			c = (nextIndex < s.length()) ? s.charAt(nextIndex) : 0;
		}

		return c >= '0' && c <= '9';
	}

	private void parseByMonthDay(ListMultimap<LaciToken, String> rules, Recurrence.Builder builder, ParseContext context) {
		parseIntegerList(BYMONTHDAY, rules, context, builder::byMonthDay);
	}

	private void parseByYearDay(ListMultimap<LaciToken, String> rules, Recurrence.Builder builder, ParseContext context) {
		parseIntegerList(BYYEARDAY, rules, context, builder::byYearDay);
	}

	private void parseByWeekNo(ListMultimap<LaciToken, String> rules, Recurrence.Builder builder, ParseContext context) {
		parseIntegerList(BYWEEKNO, rules, context, builder::byWeekNo);
	}

	private void parseByMonth(ListMultimap<LaciToken, String> rules, Recurrence.Builder builder, ParseContext context) {
		parseIntegerList(BYMONTH, rules, context, builder::byMonth);
	}

	private void parseBySetPos(ListMultimap<LaciToken, String> rules, Recurrence.Builder builder, ParseContext context) {
		parseIntegerList(BYSETPOS, rules, context, builder::bySetPos);
	}

	private void parseWkst(ListMultimap<LaciToken, String> rules, Recurrence.Builder builder, ParseContext context) {
		parseFirst(rules, WKST, value -> {
			DayOfWeek day = DayOfWeek.valueOfAbbr(value);
			if (day == null) {
				context.addWarning(7, WKST, value);
				return;
			}

			builder.workweekStarts(day);
		});
	}

	private void parseXRules(ListMultimap<LaciToken, String> rules, Recurrence.Builder builder) {
		rules.getMap().forEach(builder::xrule);
	}

	private ListMultimap<LaciToken, Object> buildComponents(T property, WriteContext context, boolean extended) {
		ListMultimap<LaciToken, Object> components = new ListMultimap<>();
		Recurrence recur = property.getValue();

		//FREQ must come first
		if (recur.getFrequency() != null) {
			components.put(FREQ, recur.getFrequency().name());
		}

		ICalDate until = recur.getUntil();
		if (until != null) {
			components.put(UNTIL, writeUntil(until, context, extended));
		}

		if (recur.getCount() != null) {
			components.put(COUNT, recur.getCount());
		}

		if (recur.getInterval() != null) {
			components.put(INTERVAL, recur.getInterval());
		}

		components.putAll(BYSECOND, recur.getBySecond());
		components.putAll(BYMINUTE, recur.getByMinute());
		components.putAll(BYHOUR, recur.getByHour());

		recur.getByDay().stream().map(byDay -> {
			Integer prefix = byDay.getNum();
			DayOfWeek day = byDay.getDay();

			String value = day.getAbbr();
			return (prefix == null) ? value : prefix + value;
		}).forEach(value -> components.put(BYDAY, value));

		components.putAll(BYMONTHDAY, recur.getByMonthDay());
		components.putAll(BYYEARDAY, recur.getByYearDay());
		components.putAll(BYWEEKNO, recur.getByWeekNo());
		components.putAll(BYMONTH, recur.getByMonth());
		components.putAll(BYSETPOS, recur.getBySetPos());

		if (recur.getWorkweekStarts() != null) {
			components.put(WKST, recur.getWorkweekStarts().getAbbr());
		}

		recur.getXRules().forEach(components::putAll);

		return components;
	}

	private String writeUntil(ICalDate until, WriteContext context, boolean extended) {
		if (!until.hasTime()) {
			return date(until).extended(extended).write();
		}

		/*
		 * RFC 5545 p.41
		 * 
		 * In the case of the "STANDARD" and "DAYLIGHT" sub-components the UNTIL
		 * rule part MUST always be specified as a date with UTC time. If
		 * specified as a DATE-TIME value, then it MUST be specified in a UTC
		 * time format.
		 */

		if (isInObservance(context)) {
			return date(until).utc(true).extended(extended).write();
		}

		/*
		 * RFC 2445 p.42
		 * 
		 * If specified as a date-time value, then it MUST be specified in an
		 * UTC time format.
		 */
		if (context.getVersion() == ICalVersion.V2_0_DEPRECATED) {
			return date(until).extended(extended).utc(true).write();
		}

		/*
		 * RFC 5545 p.41
		 * 
		 * Furthermore, if the "DTSTART" property is specified as a date with
		 * local time, then the UNTIL rule part MUST also be specified as a date
		 * with local time. If the "DTSTART" property is specified as a date
		 * with UTC time or a date with local time and time zone reference, then
		 * the UNTIL rule part MUST be specified as a date with UTC time.
		 */

		ICalComponent parent = context.getParent();
		if (parent == null) {
			return date(until).extended(extended).utc(true).write();
		}

		DateStart dtstart = parent.getProperty(DateStart.class);
		if (dtstart == null) {
			return date(until).extended(extended).utc(true).write();
		}

		/*
		 * If DTSTART is floating, then UNTIL should be floating.
		 */
		TimezoneInfo tzinfo = context.getTimezoneInfo();
		boolean dtstartFloating = tzinfo.isFloating(dtstart);
		if (dtstartFloating) {
			return date(until).extended(extended).tz(true, null).write();
		}

		/*
		 * Otherwise, UNTIL should be UTC.
		 */
		return date(until).extended(extended).utc(true).write();
	}

	private void parseFirst(ListMultimap<LaciToken, String> rules, LaciToken name, Handler<String> handler) {
		List<String> values = rules.removeAll(name);
		if (values.isEmpty()) {
			return;
		}

		String value = values.get(0);
		handler.handle(value);
	}

	private void parseIntegerList(LaciToken name, ListMultimap<LaciToken, String> rules, ParseContext context, Handler<Integer> handler) {
		List<String> values = rules.removeAll(name);
		for (String value : values) {
			try {
				handler.handle(Integer.valueOf(value));
			} catch (NumberFormatException e) {
				context.addWarning(8, name, value);
			}
		}
	}

	private interface Handler<T> {
		void handle(T value);
	}
}
