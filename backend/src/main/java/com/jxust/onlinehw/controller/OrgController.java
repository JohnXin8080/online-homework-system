package com.jxust.onlinehw.controller;

import com.jxust.onlinehw.common.Result;
import com.jxust.onlinehw.entity.Clazz;
import com.jxust.onlinehw.entity.Major;
import com.jxust.onlinehw.service.OrgService;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 专业与班级接口
 */
@RestController
@RequestMapping("/api")
public class OrgController {

    private final OrgService orgService;

    public OrgController(OrgService orgService) {
        this.orgService = orgService;
    }

    @GetMapping("/majors")
    public Result<List<Major>> majors(@RequestParam(required = false) String keyword) {
        return Result.ok(orgService.majors(keyword));
    }

    @PostMapping("/majors")
    public Result<Major> saveMajor(@RequestBody Major major) {
        return Result.ok(orgService.saveMajor(major));
    }

    @DeleteMapping("/majors/{id}")
    public Result<Void> deleteMajor(@PathVariable Long id) {
        orgService.deleteMajor(id);
        return Result.ok();
    }

    @GetMapping("/classes")
    public Result<List<Clazz>> classes(@RequestParam(required = false) String keyword,
                                      @RequestParam(required = false) Long majorId) {
        return Result.ok(orgService.classes(keyword, majorId));
    }

    @PostMapping("/classes")
    public Result<Clazz> saveClass(@RequestBody Clazz clazz) {
        return Result.ok(orgService.saveClass(clazz));
    }

    @DeleteMapping("/classes/{id}")
    public Result<Void> deleteClass(@PathVariable Long id) {
        orgService.deleteClass(id);
        return Result.ok();
    }
}
