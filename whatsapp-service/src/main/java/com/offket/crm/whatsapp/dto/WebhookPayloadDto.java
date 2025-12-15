package com.offket.crm.whatsapp.dto;

import lombok.Data;
import java.util.List;

@Data
public class WebhookPayloadDto {
    private String object;
    private List<EntryDto> entry;

    @Data
    public static class EntryDto {
        private String id;
        private List<ChangeDto> changes;
    }

    @Data
    public static class ChangeDto {
        private String field;
        private ValueDto value;
    }

    @Data
    public static class ValueDto {
        private String messaging_product;
        private MetadataDto metadata;
        private List<ContactDto> contacts;
        private List<MessageDto> messages;
        private List<StatusDto> statuses;
    }

    @Data
    public static class MetadataDto {
        private String display_phone_number;
        private String phone_number_id;
    }

    @Data
    public static class ContactDto {
        private String profile_name;
        private String wa_id;
    }

    @Data
    public static class MessageDto {
        private String id;
        private String from;
        private String timestamp;
        private TextDto text;
        private ImageDto image;
        private DocumentDto document;
        private AudioDto audio;
        private VideoDto video;
        private LocationDto location;
        private ContactsDto contacts;
        private InteractiveDto interactive;
        private ReactionDto reaction;
        private String referral;
        private ContextDto context;
        private IdentityDto identity;
        private ButtonDto button;
    }

    @Data
    public static class TextDto {
        private String body;
    }

    @Data
    public static class ImageDto {
        private String id;
        private String mime_type;
        private String sha256;
        private String caption;
    }

    @Data
    public static class DocumentDto {
        private String id;
        private String mime_type;
        private String sha256;
        private String filename;
        private String caption;
    }

    @Data
    public static class AudioDto {
        private String id;
        private String mime_type;
        private String sha256;
    }

    @Data
    public static class VideoDto {
        private String id;
        private String mime_type;
        private String sha256;
        private String caption;
    }

    @Data
    public static class LocationDto {
        private String latitude;
        private String longitude;
        private String name;
        private String address;
    }

    @Data
    public static class ContactsDto {
        // Simplified - would contain contact information
        private List<ContactInfoDto> contacts;
    }

    @Data
    public static class ContactInfoDto {
        private String name;
        private List<PhoneDto> phones;
    }

    @Data
    public static class PhoneDto {
        private String phone;
        private String type;
    }

    @Data
    public static class InteractiveDto {
        private String type;
        private ButtonReplyDto button_reply;
        private ListReplyDto list_reply;
    }

    @Data
    public static class ButtonReplyDto {
        private String id;
        private String title;
    }

    @Data
    public static class ListReplyDto {
        private String id;
        private String title;
        private String description;
    }

    @Data
    public static class ReactionDto {
        private String message_id;
        private String emoji;
    }

    @Data
    public static class ContextDto {
        private String id;
        private ReferredProductDto referred_product;
    }

    @Data
    public static class ReferredProductDto {
        private String catalog_id;
        private String product_retailer_id;
    }

    @Data
    public static class IdentityDto {
        private List<String> acknowledged;
        private String created_timestamp;
        private HashDto hash;
    }

    @Data
    public static class HashDto {
        private String value;
        private String algorithm;
    }

    @Data
    public static class ButtonDto {
        private String text;
        private String payload;
    }

    @Data
    public static class StatusDto {
        private String id;
        private String status;
        private String timestamp;
        private RecipientIdsDto recipient_ids;
        private ErrorDataDto errors;
    }

    @Data
    public static class RecipientIdsDto {
        private List<String> recipient_id;
    }

    @Data
    public static class ErrorDataDto {
        private String code;
        private String title;
        private String message;
        private String error_data;
    }
}