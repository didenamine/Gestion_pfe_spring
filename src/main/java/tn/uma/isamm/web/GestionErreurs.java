package tn.uma.isamm.web;

import org.springframework.http.HttpStatus;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;

import tn.uma.isamm.services.RegleMetierException;

@ControllerAdvice
public class GestionErreurs {

	@ExceptionHandler(RegleMetierException.class)
	@ResponseStatus(HttpStatus.BAD_REQUEST)
	public String regleMetier(RegleMetierException e, Model model) {
		model.addAttribute("erreur", e.getMessage());
		return "erreur";
	}
}
