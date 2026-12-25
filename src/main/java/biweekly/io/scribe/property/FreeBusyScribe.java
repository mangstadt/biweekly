package biweekly.io.scribe.property;

import java.time.format.DateTimeParseException;
import java.util.Date;
import java.util.EnumSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import com.github.mangstadt.vinnie.io.VObjectPropertyValues;

import biweekly.ICalDataType;
import biweekly.ICalVersion;
import biweekly.io.CannotParseException;
import biweekly.io.ParseContext;
import biweekly.io.WriteContext;
import biweekly.io.json.JCalValue;
import biweekly.io.xml.XCalElement;
import biweekly.parameter.ICalParameters;
import biweekly.property.FreeBusy;
import biweekly.util.ICalDate;
import biweekly.util.ICalDuration;
import biweekly.util.Period;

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
 * Marshals {@link FreeBusy} properties.
 * @author Michael Angstadt
 */
public class FreeBusyScribe extends ICalPropertyScribe<FreeBusy> {
	public FreeBusyScribe() {
		super(FreeBusy.class, "FREEBUSY");
	}

	@Override
	protected ICalDataType _defaultDataType(ICalVersion version) {
		return ICalDataType.PERIOD;
	}

	@Override
	protected String _writeText(FreeBusy property, WriteContext context) {
		//@formatter:off
		return VObjectPropertyValues.writeList(property.getValues().stream()
			.map(period -> periodStringBasic(period, property, context))
		.collect(Collectors.toList()));
		//@formatter:on
	}

	@Override
	protected FreeBusy _parseText(String value, ICalDataType dataType, ICalParameters parameters, ParseContext context) {
		return parse(VObjectPropertyValues.parseList(value), parameters, context);
	}

	@Override
	protected void _writeXml(FreeBusy property, XCalElement element, WriteContext context) {
		for (Period period : property.getValues()) {
			XCalElement periodElement = element.append(ICalDataType.PERIOD);

			Date start = period.getStartDate();
			if (start != null) {
				String dateStr = date(start, property, context).extended(true).write();
				periodElement.append("start", dateStr);
			}

			Date end = period.getEndDate();
			if (end != null) {
				String dateStr = date(end, property, context).extended(true).write();
				periodElement.append("end", dateStr);
			}

			ICalDuration duration = period.getDuration();
			if (duration != null) {
				String durationStr = duration.toString();
				periodElement.append("duration", durationStr);
			}
		}
	}

	@Override
	protected FreeBusy _parseXml(XCalElement element, ICalParameters parameters, ParseContext context) {
		List<XCalElement> periodElements = element.children(ICalDataType.PERIOD);
		if (periodElements.isEmpty()) {
			throw missingXmlElements(ICalDataType.PERIOD);
		}

		FreeBusy property = new FreeBusy();
		for (XCalElement periodElement : periodElements) {
			ICalDate start = parseStart(periodElement);

			ICalDate end = parseEnd(periodElement);
			if (end != null) {
				property.getValues().add(new Period(start, end));
				context.addDate(start, property, parameters);
				context.addDate(end, property, parameters);
				continue;
			}

			ICalDuration duration = parseDuration(periodElement);
			if (duration != null) {
				property.getValues().add(new Period(start, duration));
				context.addDate(start, property, parameters);
				continue;
			}

			throw new CannotParseException(13);
		}

		return property;
	}

	private ICalDate parseStart(XCalElement periodElement) {
		String startStr = periodElement.first("start");
		if (startStr == null) {
			//start is required
			throw new CannotParseException(9);
		}

		try {
			return date(startStr).parse();
		} catch (IllegalArgumentException e) {
			throw new CannotParseException(10, startStr);
		}
	}

	private ICalDate parseEnd(XCalElement periodElement) {
		String endStr = periodElement.first("end");
		if (endStr == null) {
			return null;
		}

		try {
			return date(endStr).parse();
		} catch (IllegalArgumentException e) {
			throw new CannotParseException(11, endStr);
		}
	}

	private ICalDuration parseDuration(XCalElement periodElement) {
		String durationStr = periodElement.first("duration");
		if (durationStr == null) {
			return null;
		}

		try {
			return ICalDuration.parse(durationStr);
		} catch (DateTimeParseException e) {
			throw new CannotParseException(12, durationStr);
		}
	}

	@Override
	protected JCalValue _writeJson(FreeBusy property, WriteContext context) {
		List<Period> values = property.getValues();
		if (values.isEmpty()) {
			return JCalValue.single("");
		}

		//@formatter:off
		return JCalValue.multi(values.stream()
			.map(value -> periodStringExtended(value, property, context))
		.collect(Collectors.toList()));
		//@formatter:on
	}

	private String periodStringBasic(Period period, FreeBusy property, WriteContext context) {
		return periodString(period, property, context, false);
	}

	private String periodStringExtended(Period period, FreeBusy property, WriteContext context) {
		return periodString(period, property, context, true);
	}

	private String periodString(Period period, FreeBusy property, WriteContext context, boolean extended) {
		StringBuilder sb = new StringBuilder();
		Date start = period.getStartDate();
		if (start != null) {
			String dateStr = date(start, property, context).extended(extended).write();
			sb.append(dateStr);
		}

		sb.append('/');

		Date end = period.getEndDate();
		if (end != null) {
			String dateStr = date(end, property, context).extended(extended).write();
			sb.append(dateStr);
		} else if (period.getDuration() != null) {
			sb.append(period.getDuration());
		}

		return sb.toString();
	}

	@Override
	protected FreeBusy _parseJson(JCalValue value, ICalDataType dataType, ICalParameters parameters, ParseContext context) {
		return parse(value.asMulti(), parameters, context);
	}

	private FreeBusy parse(List<String> periods, ICalParameters parameters, ParseContext context) {
		FreeBusy property = new FreeBusy();
		List<Period> values = property.getValues();

		periods.stream().map(this::parsePeriodString).forEach(values::add);

		//register dates with context
		//@formatter:off
		Stream.concat(
			values.stream().map(Period::getStartDate),
			values.stream().map(Period::getEndDate).filter(Objects::nonNull)
		).forEach(date -> context.addDate(date, property, parameters));
		//@formatter:on

		return property;
	}

	private Period parsePeriodString(String value) {
		int slash = value.indexOf('/');
		if (slash < 0) {
			throw new CannotParseException(13);
		}

		String startStr = value.substring(0, slash);
		ICalDate start;
		try {
			start = date(startStr).parse();
		} catch (IllegalArgumentException e) {
			throw new CannotParseException(10, startStr);
		}

		String endStr = value.substring(slash + 1);
		try {
			ICalDate end = date(endStr).parse();
			return new Period(start, end);
		} catch (IllegalArgumentException e) {
			//try to parse as a duration
			try {
				ICalDuration duration = ICalDuration.parse(endStr);
				return new Period(start, duration);
			} catch (DateTimeParseException e2) {
				throw new CannotParseException(14, endStr);
			}
		}
	}

	@Override
	public Set<ICalVersion> getSupportedVersions() {
		return EnumSet.of(ICalVersion.V2_0_DEPRECATED, ICalVersion.V2_0);
	}
}
