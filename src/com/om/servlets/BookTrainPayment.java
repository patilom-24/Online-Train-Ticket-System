

package com.om.servlets;

import java.io.IOException;

import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import com.om.constant.UserRole;
import com.om.utility.TrainUtil;

@WebServlet("/payment")
public class BookTrainPayment extends HttpServlet {
	private static final long serialVersionUID = 1L;

	public void doPost(HttpServletRequest req, HttpServletResponse res) throws IOException, ServletException {
		res.setContentType("text/html");
		TrainUtil.validateUserAuthorization(req, UserRole.CUSTOMER);

		// Get the booking details from the request
		int seat = Integer.parseInt(req.getParameter("seats"));
		int trainNo = Integer.parseInt(req.getParameter("trainnumber"));
		String journeyDate = req.getParameter("journeydate");
		String seatClass = req.getParameter("class");

		// Store booking details in ServletContext
		ServletContext sct = req.getServletContext();
		sct.setAttribute("seats", seat);
		sct.setAttribute("trainnumber", trainNo);
		sct.setAttribute("journeydate", journeyDate);
		sct.setAttribute("class", seatClass);

		// Forward to the payment page
		RequestDispatcher rd = req.getRequestDispatcher("Payment.html");
		rd.forward(req, res);
	}
}

