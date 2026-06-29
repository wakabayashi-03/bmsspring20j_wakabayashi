package jp.co.f1.spring.bms.controller;

import java.util.ArrayList;
import java.util.Optional;

import jakarta.annotation.PostConstruct;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.ModelAndView;

import jp.co.f1.spring.bms.dao.UserDao;
import jp.co.f1.spring.bms.entity.User;
import jp.co.f1.spring.bms.repository.UserRepository;

@Controller
public class BmsUserController {

	@Autowired
	private UserRepository userinfo;

	//EntityManager自動インスタンス化
	@PersistenceContext
	private EntityManager entityManager;

	//DAO自動インスタンス化
	@Autowired
	private UserDao userDao;

	@PostConstruct
	public void init() {
		userDao = new UserDao(entityManager);
	}

	//セッション使用
	@Autowired
	private HttpSession session;

	/*
	 * 「login」へアクセスがあった場合
	 */
	@GetMapping("/login")
	public ModelAndView loginForm(ModelAndView mav, HttpServletRequest request) {

		//渡す値の初期化
		String strUser = null;
		String strPassword = null;

		// クッキーを取得
		Cookie[] cookies = request.getCookies();

		if (cookies != null) {
			for (Cookie cookie : cookies) {
				if ("user".equals(cookie.getName())) {
					strUser = cookie.getValue();
				} else if ("password".equals(cookie.getName())) {
					strPassword = cookie.getValue();
				}
			}
		}

		// Modelにクッキーの値を追加
		mav.addObject("strUser", strUser);
		mav.addObject("strPassword", strPassword);

		// 画面に出力するViewを指定
		mav.setViewName("view/login");
		// ModelとView情報を返す
		return mav;
	}

	/*
	 * 「login」へPOST送信された場合
	 */
	@PostMapping("/login")
	public ModelAndView loginPost(@ModelAttribute @Validated User user, BindingResult result,
			ModelAndView mav, HttpServletRequest request, HttpServletResponse response, Model model) {

		//ユーザー検索
		Optional<User> optional_user = userinfo.findByUseridAndPassword(user.getUserid(), user.getPassword());

		//OptionalからArrayListに変換
		ArrayList<User> user_list = new ArrayList<>();
		// Optionalが値を持っていれば、リストに追加
		optional_user.ifPresent(user_list::add);

		//該当USER無しの場合
		if (user_list.size() == 0) {
			//エラーメッセージ
			mav.addObject("message", "入力内容に誤りがあります。");
			//リダイレクト先を指定
			mav.setViewName("view/login");
			//ModelとView情報を返す
			return mav;
		}

		//クッキーの登録
		Cookie userCookie = new Cookie("user", user.getUserid());
		userCookie.setMaxAge(60 * 60 * 24 * 5); // 5日（秒）に設定
		response.addCookie(userCookie);

		Cookie passCookie = new Cookie("password", user.getPassword());
		passCookie.setMaxAge(60 * 60 * 24 * 5);
		response.addCookie(passCookie);

		//セッションに登録
		User User = user_list.get(0);
		session.setAttribute("user", User);

		//リダイレクト先を指定
		mav = new ModelAndView("redirect:/menu");
		//ModelとView情報を返す
		return mav;
	}

	/*
	 * 「logout」へアクセスがあった場合
	 */
	@GetMapping("/logout")
	public ModelAndView logoutForm(ModelAndView mav) {

		//セッション情報をクリアする
		session.invalidate();

		//リダイレクト先を指定
		mav = new ModelAndView("redirect:/login");
		// ModelとView情報を返す
		return mav;
	}

	/**
	 * Exception発生時の処理メソッド.
	 */
	@ExceptionHandler(Exception.class)
	public ModelAndView ExceptionHandler(Exception e) {

		ModelAndView mav = new ModelAndView();

		mav.addObject("errorMessage", "エラー内容：" + e.getMessage());
		mav.addObject("cmd", "logout");
		mav.addObject("next", "[ログイン画面へ]");
		//画面に出力するViewを指定
		mav.setViewName("view/error");
		//ModelとView情報を返す
		return mav;
	}
}
