package com.bivgroup.mapper;

import com.bivgroup.dto.MailRequest;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface MailRequestMapper {

    MailRequest toMailRequest(
            String recipientEmail,
            String subject,
            String text,
            String mailType
    );
}
