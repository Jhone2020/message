package com.yang.shixione.Controller;

import com.yang.shixione.common.Result.ReturnResult;
import com.yang.shixione.websocket.MessageWebSocketHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/ws")
public class WebSocketController {

    @GetMapping("/online-count")
    public ReturnResult<Map<String, Integer>> getOnlineCount() {
        Map<String, Integer> data = new HashMap<>();
        data.put("count", MessageWebSocketHandler.getOnlineCount());
        return ReturnResult.success(data);
    }
}