package com.logic;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Handles new user registration requests from reg.html.
 */
@WebServlet("/reg")
public class RegServlet extends HttpServlet {

	private static final long serialVersionUID = 1L;
	private static final String INSERT_USER_SQL = "INSERT INTO uinfo VALUES (?, ?, ?, ?)";

	@Override
	protected void doGet(HttpServletRequest req, HttpServletResponse res)
			throws ServletException, IOException {
		res.sendRedirect("reg.html");
	}

	@Override
	protected void doPost(HttpServletRequest req, HttpServletResponse res)
			throws ServletException, IOException {

		// 1. Read and clean form inputs
		String fname = PageUtil.cleanParam(req.getParameter("fname"));
		String lname = PageUtil.cleanParam(req.getParameter("lname"));
		String uname = PageUtil.cleanParam(req.getParameter("uname"));
		String pass = PageUtil.cleanParam(req.getParameter("pass"));

		if (fname.isEmpty() || lname.isEmpty() || uname.isEmpty() || pass.isEmpty()) {
			PageUtil.sendResult(res, false, "Missing Details",
					"Please fill in all fields before submitting.",
					"Back to Register", "reg.html");
			return;
		}

		// 2. Save user into MySQL (try-with-resources closes Connection & Statement automatically)
		try (Connection con = DBUtil.getConnection();
			 PreparedStatement ps = con.prepareStatement(INSERT_USER_SQL)) {

			ps.setString(1, fname);
			ps.setString(2, lname);
			ps.setString(3, uname);
			ps.setString(4, pass);
			ps.executeUpdate();

			PageUtil.sendResult(res, true, "Registration Successful",
					"Welcome aboard, " + fname + "! Your account (" + uname + ") is ready.",
					"Go to Login", "login.html");

		} catch (Exception e) {
			PageUtil.sendResult(res, false, "Registration Failed",
					"Error: " + e.getMessage(),
					"Try Again", "reg.html");
		}
	}
}
