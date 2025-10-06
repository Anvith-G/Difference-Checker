package com.compare.files.CONTROLLERS;

import com.compare.files.SERVICES.DiffFileService;
import com.compare.files.SERVICES.DiffFileService.DiffViewModel;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@Controller
@RequestMapping("/diff")
public class FileController {

	private final DiffFileService diffFileService;

	public FileController(DiffFileService diffFileService) {
		this.diffFileService = diffFileService;
	}

	@GetMapping
	public String viewTemplate() {
		return "diff_view";
	}

	@PostMapping("/upload")
	public String handleFileUpload(@RequestParam("fileA") MultipartFile fileA,
			@RequestParam("fileB") MultipartFile fileB, @RequestParam(name = "mode", defaultValue = "word") String mode,
			Model model) throws Exception {

		DiffViewModel vm =diffFileService.diffFiles(fileA, fileB);
		model.addAttribute("leftFileName",vm.leftName());
		model.addAttribute("rightFileName",vm.rightName());
		model.addAttribute("rows",vm.rows());
		
		

		return "diff_view";
	}
	// @PostMapping("/folder-diff")
	// public String handleFolderDiff(@RequestParm("folderA"),)

}
