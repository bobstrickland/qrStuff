package org.strickland.vcard;
import ezvcard.VCard;
import ezvcard.parameter.AddressType;
import ezvcard.parameter.EmailType;
import ezvcard.parameter.TelephoneType;
import ezvcard.property.Address;
import ezvcard.property.Gender;
import ezvcard.property.Kind;
import ezvcard.property.ProductId;
import ezvcard.property.Revision;
import ezvcard.property.StructuredName;

public class Generator {

    public static void main(String[] args) throws Exception {
        VCard vcard = new VCard();

        vcard.setKind(Kind.individual());

        vcard.setGender(Gender.male());

        vcard.addLanguage("en-US");

        StructuredName n = new StructuredName();
        n.setFamily("Strickland");
        n.setGiven("Robert");
        vcard.setStructuredName(n);

        vcard.setFormattedName("Robert Strickland");

        vcard.setNickname("Bob");

        Address adr = new Address();
        adr.setStreetAddress("1539 Wood Iris Way");
        adr.setLocality("Lawrenceville");
        adr.setRegion("GA");
        adr.setPostalCode("30045");
        adr.setCountry("USA");
        adr.getTypes().add(AddressType.HOME);
        vcard.addAddress(adr);
        vcard.addTelephoneNumber("1-703-945-0592", TelephoneType.CELL);

        vcard.addEmail("robert.strickland@protonmail.com", EmailType.HOME);

        vcard.addUrl("https://www.linkedin.com/in/robert-strickland-7077881b/");
        vcard.setRevision(Revision.now());
        vcard.setExtendedProperty("X-PRODID", null);
        vcard.setProductId((ProductId)null);
        String v1 = vcard.write();
        String v2= v1 ;
        
        QrUtil.generateQRCodeFile("/home/bob/Documents/testVcard.png", v2, "vcard.png", 350);
        
        System.out.println(v2);
    }
    
    
    
    
    
    
    
}
