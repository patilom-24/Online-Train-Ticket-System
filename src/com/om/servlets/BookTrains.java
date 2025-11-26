package com.om.servlets;

import java.io.IOException;
import java.io.PrintWriter;
import java.text.SimpleDateFormat;
import java.time.LocalDate;

import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import com.om.beans.HistoryBean;
import com.om.beans.TrainBean;
import com.om.beans.TrainException;
import com.om.constant.ResponseCode;
import com.om.constant.UserRole;
import com.om.service.BookingService;
import com.om.service.TrainService;
import com.om.service.impl.BookingServiceImpl;
import com.om.service.impl.TrainServiceImpl;
import com.om.utility.TrainUtil;

@WebServlet("/booktrains")
public class BookTrains extends HttpServlet {

	private static final long serialVersionUID = 1L;
	private TrainService trainService = new TrainServiceImpl();
	private BookingService bookingService = new BookingServiceImpl();

	public void doPost(HttpServletRequest req, HttpServletResponse res) throws IOException, ServletException {
		PrintWriter pw = res.getWriter();
		res.setContentType("text/html");
		TrainUtil.validateUserAuthorization(req, UserRole.CUSTOMER);

		RequestDispatcher rd = req.getRequestDispatcher("UserHome.html");
		rd.include(req, res);

		ServletContext sct = req.getServletContext();

		try {
			Integer seat = (Integer) sct.getAttribute("seats");
			Integer trainNo = (Integer) sct.getAttribute("trainnumber");
			String journeyDate = (String) sct.getAttribute("journeydate");
			String seatClass = (String) sct.getAttribute("class");

			// Check for missing booking details
			if (seat == null || trainNo == null || journeyDate == null || seatClass == null) {
				pw.println("<div class='tab'><p1 class='menu red'>Missing booking details! Please try again.</p1></div>");
				return;
			}

			String userMailId = TrainUtil.getCurrentUserEmail(req);

			SimpleDateFormat inputFormat = new SimpleDateFormat("yyyy-MM-dd");
			SimpleDateFormat outputFormat = new SimpleDateFormat("dd-MMM-yyyy");
			java.util.Date utilDate = inputFormat.parse(journeyDate);
			String formattedDate = outputFormat.format(utilDate);

			TrainBean train = trainService.getTrainById(trainNo);

			if (train != null) {
				int avail = train.getSeats();
				if (seat > avail) {
					pw.println("<div class='tab'><p1 class='menu red'>Only " + avail
							+ " Seats are Available in this Train!</p1></div>");
				} else if (seat <= avail) {
					avail -= seat;
					train.setSeats(avail);
					String responseCode = trainService.updateTrain(train);

					if (ResponseCode.SUCCESS.toString().trim().equalsIgnoreCase(responseCode.trim())) {
						HistoryBean bookingDetails = new HistoryBean();
						Double totalAmount = train.getFare() * seat;

						bookingDetails.setAmount(totalAmount);
						bookingDetails.setFrom_stn(train.getFrom_stn());
						bookingDetails.setTo_stn(train.getTo_stn());
						bookingDetails.setTr_no(trainNo);
						bookingDetails.setSeats(seat);
						bookingDetails.setMailId(userMailId);
						bookingDetails.setDate(formattedDate);

						HistoryBean transaction = bookingService.createHistory(bookingDetails);

						pw.println("<div class='tab'><p class='menu green'>" + seat +
								" Seats Booked Successfully!<br/><br/> Your Transaction Id is: " +
								transaction.getTransId() + "</p></div>");

						pw.println("<div class='tab'><p class='menu'>" +
								"<table>" +
								"<tr><td>PNR No: </td><td colspan='3' style='color:blue;'>" + transaction.getTransId() + "</td></tr>" +
								"<tr><td>Train Name: </td><td>" + train.getTr_name() + "</td>" +
								"<td>Train No: </td><td>" + transaction.getTr_no() + "</td></tr>" +
								"<tr><td>Booked From: </td><td>" + transaction.getFrom_stn() + "</td>" +
								"<td>To Station: </td><td>" + transaction.getTo_stn() + "</td></tr>" +
								"<tr><td>Date Of Journey:</td><td>" + transaction.getDate() + "</td>" +
								"<td>Time(HH:MM):</td><td>11:23</td></tr>" +
								"<tr><td>Passengers: </td><td>" + transaction.getSeats() + "</td>" +
								"<td>Class: </td><td>" + seatClass + "</td></tr>" +
								"<tr><td>Booking Status: </td><td style='color:green;'>CNF/S10/35</td>" +
								"<td>Amount Paid:</td><td>&#8377; " + transaction.getAmount() + "</td></tr>" +
								"</table></p></div>");
					} else {
						pw.println("<div class='tab'><p1 class='menu red'>Transaction Declined. Try Again!</p1></div>");
					}
				}
			} else {
				pw.println("<div class='tab'><p1 class='menu'>Invalid Train Number !</p1></div>");
			}

		} catch (Exception e) {
			throw new TrainException(422, this.getClass().getName() + "_FAILED", e.getMessage());
		} finally {
			// Remove the attributes after processing to prevent reuse in subsequent requests
			sct.removeAttribute("seats");
			sct.removeAttribute("trainnumber");
			sct.removeAttribute("journeydate");
			sct.removeAttribute("class");
		}
	}
}
