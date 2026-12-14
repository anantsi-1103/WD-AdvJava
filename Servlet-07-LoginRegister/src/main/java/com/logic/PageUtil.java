package com.logic;

import java.io.IOException;
import java.io.PrintWriter;

import javax.servlet.http.HttpServletResponse;

/**
 * Builds clean, consistent HTML response cards for Servlets using style.css.
 */
public class PageUtil {

	private PageUtil() {
		// Utility class; prevent instantiation
	}

	/**
	 * Sends a styled result page (success or error) to the browser.
	 */
	public static void sendResult(
			HttpServletResponse res,
			boolean success,
			String title,
			String message,
			String buttonText,
			String buttonHref) throws IOException {

		res.setContentType("text/html; charset=UTF-8");

		String iconClass = success ? "success" : "error";
		String iconSymbol = success ? "&#10003;" : "!";
		String badgeText = success ? "Success" : "Notice";

		String footerHtml = "index.html".equals(buttonHref)
				? "<p>Want to switch accounts? <a href=\"login.html\">Login again</a></p>"
				: "<a href=\"index.html\" class=\"back-link\">&larr; Back to Home</a>";

		String html = """
				<!DOCTYPE html>
				<html lang="en">
				<head>
					<meta charset="UTF-8">
					<meta name="viewport" content="width=device-width, initial-scale=1.0">
					<title>%s - Java Devs</title>
					<link rel="stylesheet" href="style.css">
				</head>
				<body>
					<main class="card">
						<div class="card-header">
							<div class="status-icon %s">%s</div>
							<span class="badge">%s</span>
							<h2>%s</h2>
							<p class="subtitle">%s</p>
						</div>
						<a href="%s" class="btn btn-primary">%s</a>
						<div class="card-footer">
							%s
						</div>
					</main>
				</body>
				</html>
				""".formatted(
				escapeHtml(title),
				iconClass,
				iconSymbol,
				badgeText,
				escapeHtml(title),
				escapeHtml(message),
				buttonHref,
				escapeHtml(buttonText),
				footerHtml);

		PrintWriter out = res.getWriter();
		out.print(html);
	}

	/**
	 * Returns a trimmed parameter or an empty string if missing.
	 */
	public static String cleanParam(String value) {
		return value == null ? "" : value.trim();
	}

	/**
	 * Escapes special HTML characters so user input renders safely.
	 */
	private static String escapeHtml(String text) {
		if (text == null) {
			return "";
		}
		return text
				.replace("&", "&amp;")
				.replace("<", "&lt;")
				.replace(">", "&gt;")
				.replace("\"", "&quot;")
				.replace("'", "&#39;");
	}
}
