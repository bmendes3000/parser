package com.ef.domain.model;

import java.time.LocalDateTime;

/**
 * One line of the access log, parsed.
 *
 * <p>Original field names and meaning are preserved; dates moved from
 * {@code java.util.Date} to {@code java.time.LocalDateTime}.</p>
 */
public class AccessDetailLog {

	/** Full date/time of the access. */
	private LocalDateTime dtAccess;

	/** Client IP address. */
	private String addressIp;

	/** HTTP method called. */
	private String methodHttp;

	/** Return code of the web application, as written in the log. */
	private String returnCode;

	/** Local (path) accessed by the client. */
	private String localAccess;

	public final LocalDateTime getDtAccess() {
		return dtAccess;
	}

	public final void setDtAccess(final LocalDateTime value) {
		this.dtAccess = value;
	}

	public final String getAddressIp() {
		return addressIp;
	}

	public final void setAddressIp(final String value) {
		this.addressIp = value;
	}

	public final String getMethodHttp() {
		return methodHttp;
	}

	public final void setMethodHttp(final String value) {
		this.methodHttp = value;
	}

	public final String getReturnCode() {
		return returnCode;
	}

	public final void setReturnCode(final String value) {
		this.returnCode = value;
	}

	public final String getLocalAccess() {
		return localAccess;
	}

	public final void setLocalAccess(final String value) {
		this.localAccess = value;
	}

	@Override
	public String toString() {
		return "AccessDetailLog: [dtAccess=" + dtAccess + ", addressIp=" + addressIp + ", methodHttp=" + methodHttp
				+ ", returnCode=" + returnCode + ", localAccess=" + localAccess + "]";
	}

}
