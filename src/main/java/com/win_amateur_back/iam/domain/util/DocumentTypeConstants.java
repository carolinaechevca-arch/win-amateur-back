package com.win_amateur_back.iam.domain.util;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class DocumentTypeConstants {

	public static final String CITIZENSHIP_CARD_LABEL = "Cédula de ciudadanía";
	public static final String IDENTITY_CARD_LABEL = "Tarjeta de identidad";
	public static final String FOREIGNER_ID_LABEL = "Cédula de extranjería";
	public static final String PASSPORT_LABEL = "Pasaporte";
	public static final String OTHER_LABEL = "Otro";
	public static final String EMPTY_DOCUMENT_CODE = "";
}
