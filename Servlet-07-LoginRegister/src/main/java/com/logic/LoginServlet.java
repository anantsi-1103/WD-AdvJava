package com.logic;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Handles user login requests from login.html.
 */
@WebServlet("/login")
public class LoginServlet extends HttpServlet {

	private static final long serialVersionUID = 1L;
	private static final String LOGIN_SQL = "SELECT * FROM uinfo WHERE uname = ? AND pass = ?";

	@Override
	protected void doGet(HttpServletRequest req, HttpServletResponse res)
			throws ServletException, IOException {
		res.sendRedirect("login.html");
	}

	@Override
	protected void doPost(HttpServletRequest req, HttpServletResponse res)
			throws ServletException, IOException {

		// 1. Read and clean login credentials
		String uname = PageUtil.cleanParam(req.getParameter("uname"));
		String pass = PageUtil.cleanParam(req.getParameter("pass"));

		if (uname.isEmpty() || pass.isEmpty()) {
			PageUtil.sendResult(res, false, "Missing Credentials",
					"Please enter both username and password.",
					"Back to Login", "login.html");
			return;
		}

		// 2. Check credentials against MySQL (resources close automatically)
		try (Connection con = DBUtil.getConnection();
			 PreparedStatement ps = con.prepareStatement(LOGIN_SQL)) {

			ps.setString(1, uname);
			ps.setString(2, pass);

			try (ResultSet rs = ps.executeQuery()) {
				if (rs.next()) {
					PageUtil.sendResult(res, true, "Welcome, " + uname + "!",
							"You have logged in successfully.",
							"Back to Home", "index.html");
				} else {
					PageUtil.sendResult(res, false, "Login Failed",
							"Invalid username or password. Please try again.",
							"Try Again", "login.html");
				}
			}

		} catch (Exception e) {
			PageUtil.sendResult(res, false, "Login Error",
					"Error: " + e.getMessage(),
					"Try Again", "login.html");
		}
	}
}
