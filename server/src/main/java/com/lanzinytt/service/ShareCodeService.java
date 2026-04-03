package com.lanzinytt.service;

import com.lanzinytt.dto.ShareCodeDTO;
import com.lanzinytt.entity.ShareCode;

public interface ShareCodeService{

    ShareCode newShareCode(ShareCodeDTO shareCodeDTO);
    
}
