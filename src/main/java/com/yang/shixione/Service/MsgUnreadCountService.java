package com.yang.shixione.Service;

import org.springframework.stereotype.Service;

@Service
public interface MsgUnreadCountService {
    Integer getUnread(Long userId);

    void decrUnread(Long userId);

    void clearUnread(Long userId);

    void incrUnread(Long userId);
}
