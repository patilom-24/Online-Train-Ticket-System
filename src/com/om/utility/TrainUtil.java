package com.om.utility;

import java.util.Arrays;
import java.util.Optional;
import java.util.UUID;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;

import com.om.beans.TrainException;
import com.om.beans.UserBean;
import com.om.constant.ResponseCode;
import com.om.constant.UserRole;
import com.om.service.UserService;
import com.om.service.impl.UserServiceImpl;

public class TrainUtil {

	public static Optional<String> readCookie(jakarta.servlet.http.HttpServletRequest req, String key) {
		jakarta.servlet.http.Cookie[] cookies = req.getCookies();
		if (cookies == null) {
			return Optional.empty();  
		}
		return Arrays.stream(cookies).filter(c -> key.equals(c.getName())).map(Cookie::getValue).findAny();
	}

	public static String login(jakarta.servlet.http.HttpServletRequest req, jakarta.servlet.http.HttpServletResponse res, UserRole userRole,
			String username, String password) {
		UserService userService = new UserServiceImpl(userRole);
		String responseCode = ResponseCode.UNAUTHORIZED.toString();
		try {
			UserBean user = userService.loginUser(username, password);

			// Add the user details to the ServletContext with key as role name
			req.getServletContext().setAttribute(userRole.toString(), user);

			// Store the user firstName and mailId in the http session
			req.getSession().setAttribute("uName", user.getFName());
			req.getSession().setAttribute("mailid", user.getMailId());

			// Add the sessionId to the cookie with key as sessionId
			Cookie cookie = new Cookie("sessionIdFor" + userRole.toString(), UUID.randomUUID().toString());

			// set the max age for the cookie
			cookie.setMaxAge(600); // Expires after 10 MIN

			// add the cookie to the response
			res.addCookie(cookie);

			// set the responseCode to success
			responseCode = ResponseCode.SUCCESS.toString();

		} catch (TrainException e) {
			responseCode += " : " + e.getMessage();
		}

		return responseCode;
	}

	public static boolean isLoggedIn(jakarta.servlet.http.HttpServletRequest req, UserRole userRole) {
		Optional<String> sessionId = readCookie(req, "sessionIdFor" + userRole.toString());
		return sessionId != null && sessionId.isPresent();
	}

	public static void validateUserAuthorization(jakarta.servlet.http.HttpServletRequest req, UserRole userRole) throws TrainException {
		if (!isLoggedIn(req, userRole)) {
			throw new TrainException(ResponseCode.SESSION_EXPIRED);
		}
	}

	public static boolean logout(jakarta.servlet.http.HttpServletResponse res) {

		// Set the max age to 0 for the admin and customer cookies
		Cookie cookie = new Cookie("sessionIdFor" + UserRole.ADMIN.toString(), UUID.randomUUID().toString());
		cookie.setMaxAge(0);

		Cookie cookie2 = new Cookie("sessionIdFor" + UserRole.CUSTOMER.toString(), UUID.randomUUID().toString());
		cookie2.setMaxAge(0);

		res.addCookie(cookie);
		res.addCookie(cookie2);

		return true;
	}

	public static String getCurrentUserName(HttpServletRequest req) {
		return (String) req.getSession().getAttribute("uName");
	}

	public static String getCurrentUserEmail(HttpServletRequest req) {
		return (String) req.getSession().getAttribute("mailid");
	}

	public static UserBean getCurrentCustomer(HttpServletRequest req) {
		return (UserBean) req.getServletContext().getAttribute(UserRole.CUSTOMER.toString());
	}
}
