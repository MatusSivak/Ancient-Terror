package sk.sivak.eldritchhorror.core.model.util;

import org.apache.log4j.LogManager;
import org.apache.log4j.Logger;
import sk.sivak.eldritchhorror.core.constants.investigator.InvestigatorId;
import sk.sivak.eldritchhorror.core.constants.investigator.InvestigatorInfo;
import sk.sivak.eldritchhorror.core.constants.investigator.Stat;
import sk.sivak.eldritchhorror.core.constants.location.LocationId;
import sk.sivak.eldritchhorror.core.model.Investigator;
import sk.sivak.eldritchhorror.core.model.InvestigatorWrite;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;

import static sk.sivak.eldritchhorror.core.constants.location.LocationId.SAN_FRANCISCO;
import static sk.sivak.eldritchhorror.core.constants.location.LocationId.SPACE_16;
import static sk.sivak.eldritchhorror.core.constants.location.LocationId.SPACE_19;
import static sk.sivak.eldritchhorror.core.constants.location.LocationId.SPACE_21;
import static sk.sivak.eldritchhorror.core.constants.location.LocationId.SPACE_3;
import static sk.sivak.eldritchhorror.core.constants.location.LocationId.SPACE_5;
import static sk.sivak.eldritchhorror.core.constants.location.LocationId.SPACE_6;
import static sk.sivak.eldritchhorror.core.constants.location.LocationId.THE_PYRAMIDS;

/**
 * @author msivak
 */
public class InvestigatorsHelper {

    private static final Logger logger = LogManager.getLogger(InvestigatorsHelper.class);

    public static List<InvestigatorInfo> initAvailableInvestigators(boolean bonusInvestigatorsPurchased) {
        List<InvestigatorInfoImpl> response = new ArrayList<>();
        response.add(createBountyHunter());
        response.add(createSpy());
        response.add(createTheEntertainer());
        response.add(createAstronomer());
        response.add(createSailor());
        response.add(createPsychic());
        response.add(createExpeditionLeader());
        response.add(createExConvict());
        response.add(createSoldier());
        response.add(createMusician());
        response.add(createPolitician());
        response.add(createMartialArtist());
        response.add(createRedeemedCultist());
        response.add(createActress());
        response.add(createShaman());
        response.add(createRookieCop());

        // In-App Purchase
        if (bonusInvestigatorsPurchased) {
            response.add(createBootlegger());
            response.add(createHandyman());
            response.add(createViolinist());
            response.add(createWaitress());
            response.add(createButler());
            response.add(createPriest());
            response.add(createNun());
            response.add(createExplorer());
            response.add(createReporter());
            response.add(createProfessor());
            response.add(createDilettante());
            response.add(createSalesman());
            response.add(createDoctor());
            response.add(createAviator());
        }

        for (InvestigatorInfoImpl investigatorInfo : response) {
            investigatorInfo.setBio(InvestigatorBioHelper.getBio(investigatorInfo.getInvestigatorId()));
        }
        logger.info("Created " + response.size() + " available investigators");
        Collections.shuffle(response);
        return new LinkedList<>(response);
    }

    public static List<? extends InvestigatorInfo> initLockedInvestigators() {
        ArrayList<InvestigatorInfoImpl> response = new ArrayList<>();
        response.add(createBootlegger());
        response.add(createHandyman());
        response.add(createViolinist());
        response.add(createWaitress());
        response.add(createButler());
        response.add(createPriest());
        response.add(createNun());
        response.add(createExplorer());
        response.add(createReporter());
        response.add(createProfessor());
        response.add(createDilettante());
        response.add(createSalesman());
        response.add(createDoctor());
        response.add(createAviator());
        for (InvestigatorInfoImpl investigatorInfo : response) {
            investigatorInfo.setBio(InvestigatorBioHelper.getBio(investigatorInfo.getInvestigatorId()));
        }
        return response;
    }


    private static InvestigatorInfoImpl createButler() {
        InvestigatorInfoImpl info = new InvestigatorInfoImpl();
        info.setInvestigatorId(InvestigatorId.THE_BUTLER);
        info.setInvestigatorName("Edmund Vale");
        info.setMaxHealth(4);
        info.setMaxSanity(6);
        info.setLocationId(LocationId.LONDON);
        info.setStats(2, 4, 4, 1, 3);
        info.setActionText("investigator.special.the_butler.action");
        info.setAbilityText("investigator.special.the_butler.ability");
        info.setQuote("The guests have vanished.\nTheir appointments have not.");
        return info;
    }

    private static InvestigatorInfoImpl createPriest() {
        InvestigatorInfoImpl info = new InvestigatorInfoImpl();
        info.setInvestigatorId(InvestigatorId.THE_PRIEST);
        info.setInvestigatorName("Father Tomas Vela");
        info.setMaxHealth(6);
        info.setMaxSanity(8);
        info.setLocationId(LocationId.ROME);
        info.setStats(3, 2, 2, 1, 4);
        info.setActionText("investigator.special.the_priest.action");
        info.setAbilityText("investigator.special.the_priest.ability");
        info.setQuote("An impossible address\nstill deserves an answer.");
        return info;
    }

    private static InvestigatorInfoImpl createNun() {
        InvestigatorInfoImpl info = new InvestigatorInfoImpl();
        info.setInvestigatorId(InvestigatorId.THE_NUN);
        info.setInvestigatorName("Sister Beatrice");
        info.setMaxHealth(4);
        info.setMaxSanity(6);
        info.setLocationId(LocationId.SPACE_15);
        info.setStats(3, 2, 3, 1, 5);
        info.setActionText("investigator.special.the_nun.action");
        info.setAbilityText("investigator.special.the_nun.ability");
        info.setQuote("Tell me your name.\nLet the thing inside you listen.");
        return info;
    }

    private static InvestigatorInfoImpl createExplorer() {
        InvestigatorInfoImpl info = new InvestigatorInfoImpl();
        info.setInvestigatorId(InvestigatorId.THE_EXPLORER);
        info.setInvestigatorName("Ada Renshaw");
        info.setMaxHealth(6);
        info.setMaxSanity(4);
        info.setLocationId(LocationId.THE_HEART_OF_AFRICA);
        info.setStats(2, 2, 5, 3, 2);
        info.setActionText("investigator.special.the_explorer.action");
        info.setAbilityText("investigator.special.the_explorer.ability");
        info.setQuote("If the road moves overnight,\nwe survey it again at dawn.");
        return info;
    }

    private static InvestigatorInfoImpl createReporter() {
        InvestigatorInfoImpl info = new InvestigatorInfoImpl();
        info.setInvestigatorId(InvestigatorId.THE_REPORTER);
        info.setInvestigatorName("Felix Mercer");
        info.setMaxHealth(5);
        info.setMaxSanity(5);
        info.setLocationId(LocationId.SPACE_1);
        info.setStats(2, 4, 4, 2, 2);
        info.setActionText("investigator.special.the_reporter.action");
        info.setAbilityText("investigator.special.the_reporter.ability");
        info.setQuote("Tomorrow's paper is on my desk.\nWe have until midnight to change it.");
        return info;
    }

    private static InvestigatorInfoImpl createProfessor() {
        InvestigatorInfoImpl info = new InvestigatorInfoImpl();
        info.setInvestigatorId(InvestigatorId.THE_PROFESSOR);
        info.setInvestigatorName("Professor Gideon Bell");
        info.setMaxHealth(4);
        info.setMaxSanity(4);
        info.setLocationId(LocationId.ARKHAM);
        info.setStats(5, 3, 3, 1, 3);
        info.setActionText("investigator.special.the_professor.action");
        info.setAbilityText("investigator.special.the_professor.ability");
        info.setQuote("I called the tablet a forgery.\nI owe the dead a correction.");
        return info;
    }

    private static InvestigatorInfoImpl createDilettante() {
        InvestigatorInfoImpl info = new InvestigatorInfoImpl();
        info.setInvestigatorId(InvestigatorId.THE_DILETTANTE);
        info.setInvestigatorName("Vivienne Harcourt");
        info.setMaxHealth(6);
        info.setMaxSanity(6);
        info.setLocationId(LocationId.SPACE_8);
        info.setStats(2, 4, 2, 2, 3);
        info.setActionText("investigator.special.the_dilettante.action");
        info.setAbilityText("investigator.special.the_dilettante.ability");
        info.setQuote("These fares were paid in full.\nSomeone owes us a safe arrival.");
        return info;
    }

    private static InvestigatorInfoImpl createSalesman() {
        InvestigatorInfoImpl info = new InvestigatorInfoImpl();
        info.setInvestigatorId(InvestigatorId.THE_SALESMAN);
        info.setInvestigatorName("Arthur Fenwick");
        info.setMaxHealth(5);
        info.setMaxSanity(7);
        info.setLocationId(LocationId.LONDON);
        info.setStats(1, 4, 3, 2, 3);
        info.setActionText("investigator.special.the_salesman.action");
        info.setAbilityText("investigator.special.the_salesman.ability");
        info.setQuote("That is my signature on the receipt.\nI intend to find out who wrote it.");
        return info;
    }

    private static InvestigatorInfoImpl createDoctor() {
        InvestigatorInfoImpl info = new InvestigatorInfoImpl();
        info.setInvestigatorId(InvestigatorId.THE_DOCTOR);
        info.setInvestigatorName("Dr. Clara Vance");
        info.setMaxHealth(5);
        info.setMaxSanity(5);
        info.setLocationId(LocationId.BUENOS_AIRES);
        info.setStats(4, 2, 3, 2, 3);
        info.setActionText("investigator.special.the_doctor.action");
        info.setAbilityText("investigator.special.the_doctor.ability");
        info.setQuote("Keep the lantern steady.\nWe are not losing anyone tonight.");
        return info;
    }

    private static InvestigatorInfoImpl createAviator() {
        InvestigatorInfoImpl info = new InvestigatorInfoImpl();
        info.setInvestigatorId(InvestigatorId.THE_AVIATOR);
        info.setInvestigatorName("Jack Halvorsen");
        info.setMaxHealth(6);
        info.setMaxSanity(6);
        info.setLocationId(LocationId.SYDNEY);
        info.setStats(1, 2, 4, 3, 3);
        info.setActionText("investigator.special.the_aviator.action");
        info.setAbilityText("investigator.special.the_aviator.ability");
        info.setQuote("Give me a clear runway\nand enough fuel to outrun the dark.");
        return info;
    }

    private static InvestigatorInfoImpl createExpeditionLeader() {
        InvestigatorInfoImpl investigatorInfo = new InvestigatorInfoImpl();
        investigatorInfo.setInvestigatorId(InvestigatorId.THE_EXPEDITION_LEADER);
        investigatorInfo.setInvestigatorName("Rafael Serrano");
        investigatorInfo.setMaxHealth(7);
        investigatorInfo.setMaxSanity(5);
        investigatorInfo.setLocationId(LocationId.BUENOS_AIRES);
        investigatorInfo.setStats(2, 2, 4, 3, 2);
        investigatorInfo.setActionText("investigator.special.the_expedition_leader.action");
        investigatorInfo.setAbilityText("investigator.special.the_expedition_leader.ability");
        investigatorInfo.setQuote("Count the party at every crossing.\nUse names, never numbers.");
        return investigatorInfo;
    }

    private static InvestigatorInfoImpl createMusician() {
        InvestigatorInfoImpl investigatorInfo = new InvestigatorInfoImpl();
        investigatorInfo.setInvestigatorId(InvestigatorId.THE_MUSICIAN);
        investigatorInfo.setInvestigatorName("Isaiah Reed");
        investigatorInfo.setMaxHealth(5);
        investigatorInfo.setMaxSanity(7);
        investigatorInfo.setLocationId(SPACE_6);
        investigatorInfo.setStats(2, 3, 2, 2, 4);
        investigatorInfo.setActionText("investigator.special.the_musician.action");
        investigatorInfo.setAbilityText("investigator.special.the_musician.ability");
        investigatorInfo.setQuote("Someone is missing from this song.\nI'll keep playing until I know who.");
        return investigatorInfo;
    }

    private static InvestigatorInfoImpl createMartialArtist() {
        InvestigatorInfoImpl investigatorInfo = new InvestigatorInfoImpl();
        investigatorInfo.setInvestigatorId(InvestigatorId.THE_MARTIAL_ARTIST);
        investigatorInfo.setInvestigatorName("Lin Meizhen");
        investigatorInfo.setMaxHealth(6);
        investigatorInfo.setMaxSanity(4);
        investigatorInfo.setLocationId(LocationId.SHANGHAI);
        investigatorInfo.setStats(2, 1, 3, 5, 3);
        investigatorInfo.setActionText("investigator.special.the_martial_artist.action");
        investigatorInfo.setAbilityText("investigator.special.the_martial_artist.ability");
        investigatorInfo.setQuote("Watch its feet.\nEven a nightmare must shift its weight.");
        return investigatorInfo;
    }

    private static InvestigatorInfoImpl createRookieCop() {
        InvestigatorInfoImpl investigatorInfo = new InvestigatorInfoImpl();
        investigatorInfo.setInvestigatorId(InvestigatorId.THE_ROOKIE_COP);
        investigatorInfo.setInvestigatorName("Owen Kessler");
        investigatorInfo.setMaxHealth(7);
        investigatorInfo.setMaxSanity(7);
        investigatorInfo.setLocationId(LocationId.SPACE_1);
        investigatorInfo.setStats(1, 2, 3, 3, 3);
        investigatorInfo.setActionText("investigator.special.the_rookie_cop.action");
        investigatorInfo.setAbilityText("investigator.special.the_rookie_cop.ability");
        investigatorInfo.setQuote("They lost my report twice.\nThis copy stays with me.");
        return investigatorInfo;
    }

    private static InvestigatorInfoImpl createBootlegger() {
        InvestigatorInfoImpl investigatorInfo = new InvestigatorInfoImpl();
        investigatorInfo.setInvestigatorId(InvestigatorId.THE_BOOTLEGGER);
        investigatorInfo.setInvestigatorName("Declan Rook");
        investigatorInfo.setMaxHealth(7);
        investigatorInfo.setMaxSanity(5);
        investigatorInfo.setLocationId(LocationId.SPACE_5);
        investigatorInfo.setStats(1, 3, 3, 3, 3);
        investigatorInfo.setActionText("investigator.special.the_bootlegger.action");
        investigatorInfo.setAbilityText("investigator.special.the_bootlegger.ability");
        investigatorInfo.setQuote("I know every toll on this road.\nNone of them used to ask for years.");
        return investigatorInfo;
    }

    private static InvestigatorInfoImpl createHandyman() {
        InvestigatorInfoImpl investigatorInfo = new InvestigatorInfoImpl();
        investigatorInfo.setInvestigatorId(InvestigatorId.THE_HANDYMAN);
        investigatorInfo.setInvestigatorName("Walter Briggs");
        investigatorInfo.setMaxHealth(8);
        investigatorInfo.setMaxSanity(4);
        investigatorInfo.setLocationId(LocationId.ARKHAM);
        investigatorInfo.setStats(2, 1, 3, 4, 3);
        investigatorInfo.setActionText("investigator.special.the_handyman.action");
        investigatorInfo.setAbilityText("investigator.special.the_handyman.ability");
        investigatorInfo.setQuote("That knocking isn't in the pipes.\nHand me the other wrench.");
        return investigatorInfo;
    }

    private static InvestigatorInfoImpl createViolinist() {
        InvestigatorInfoImpl investigatorInfo = new InvestigatorInfoImpl();
        investigatorInfo.setInvestigatorId(InvestigatorId.THE_VIOLINIST);
        investigatorInfo.setInvestigatorName("Celia Voss");
        investigatorInfo.setMaxHealth(4);
        investigatorInfo.setMaxSanity(4);
        investigatorInfo.setLocationId(LocationId.SYDNEY);
        investigatorInfo.setStats(4, 3, 3, 1, 4);
        investigatorInfo.setActionText("investigator.special.the_violinist.action");
        investigatorInfo.setAbilityText("investigator.special.the_violinist.ability");
        investigatorInfo.setQuote("Leave the final bar unplayed.\nSomething is waiting for its cue.");
        return investigatorInfo;
    }

    private static InvestigatorInfoImpl createWaitress() {
        InvestigatorInfoImpl investigatorInfo = new InvestigatorInfoImpl();
        investigatorInfo.setInvestigatorId(InvestigatorId.THE_WAITRESS);
        investigatorInfo.setInvestigatorName("Mabel Hensley");
        investigatorInfo.setMaxHealth(7);
        investigatorInfo.setMaxSanity(5);
        investigatorInfo.setLocationId(LocationId.LONDON);
        investigatorInfo.setStats(4, 2, 2, 2, 3);
        investigatorInfo.setActionText("investigator.special.the_waitress.action");
        investigatorInfo.setAbilityText("investigator.special.the_waitress.ability");
        investigatorInfo.setQuote("Coffee first.\nThen tell me which year you came from.");
        return investigatorInfo;
    }

    private static InvestigatorInfoImpl createRedeemedCultist() {
        InvestigatorInfoImpl investigatorInfo = new InvestigatorInfoImpl();
        investigatorInfo.setInvestigatorId(InvestigatorId.THE_REDEEMED_CULTIST);
        investigatorInfo.setInvestigatorName("Estelle Ward");
        investigatorInfo.setMaxHealth(6);
        investigatorInfo.setMaxSanity(4);
        investigatorInfo.setLocationId(LocationId.SPACE_7);
        investigatorInfo.setStats(4, 3, 2, 4, 1);
        investigatorInfo.setActionText("investigator.special.the_redeemed_cultist.action");
        investigatorInfo.setAbilityText("investigator.special.the_redeemed_cultist.ability");
        investigatorInfo.setQuote("I balanced their books.\nNow I'm here to settle the account.");
        return investigatorInfo;
    }

    private static InvestigatorInfoImpl createActress() {
        InvestigatorInfoImpl investigatorInfo = new InvestigatorInfoImpl();
        investigatorInfo.setInvestigatorId(InvestigatorId.THE_ACTRESS);
        investigatorInfo.setInvestigatorName("Rosalind Keene");
        investigatorInfo.setMaxHealth(5);
        investigatorInfo.setMaxSanity(5);
        investigatorInfo.setLocationId(LocationId.TOKYO);
        investigatorInfo.setStats(3, 5, 2, 1, 3);
        investigatorInfo.setActionText("investigator.special.the_actress.action");
        investigatorInfo.setAbilityText("investigator.special.the_actress.ability");
        investigatorInfo.setQuote("I know this woman's lines.\nI need to find out where she lives.");
        return investigatorInfo;
    }

    private static InvestigatorInfoImpl createShaman() {
        InvestigatorInfoImpl investigatorInfo = new InvestigatorInfoImpl();
        investigatorInfo.setInvestigatorId(InvestigatorId.THE_SHAMAN);
        investigatorInfo.setInvestigatorName("Nneka Okorie");
        investigatorInfo.setMaxHealth(4);
        investigatorInfo.setMaxSanity(8);
        investigatorInfo.setLocationId(LocationId.SPACE_15);
        investigatorInfo.setStats(4, 2, 2, 1, 4);
        investigatorInfo.setActionText("investigator.special.the_shaman.action");
        investigatorInfo.setAbilityText("investigator.special.the_shaman.ability");
        investigatorInfo.setQuote("Let the well finish speaking.\nThen we will hear the living.");
        return investigatorInfo;
    }

    private static InvestigatorInfoImpl createSpy() {
        InvestigatorInfoImpl investigatorInfo = new InvestigatorInfoImpl();
        investigatorInfo.setInvestigatorId(InvestigatorId.THE_SPY);
        investigatorInfo.setInvestigatorName("Vera Ashford");
        investigatorInfo.setMaxHealth(4);
        investigatorInfo.setMaxSanity(4);
        investigatorInfo.setLocationId(SPACE_16);
        investigatorInfo.setStats(2, 4, 5, 2, 2);
        investigatorInfo.setActionText("investigator.special.the_spy.action");
        investigatorInfo.setAbilityText("investigator.special.the_spy.ability");
        investigatorInfo.setQuote("An erased destination leaves a mark.\nThat is where we begin.");
        return investigatorInfo;
    }

    private static InvestigatorInfoImpl createAstronomer() {
        InvestigatorInfoImpl investigatorInfo = new InvestigatorInfoImpl();
        investigatorInfo.setInvestigatorId(InvestigatorId.THE_ASTRONOMER);
        investigatorInfo.setInvestigatorName("Elias Venn");
        investigatorInfo.setMaxHealth(5);
        investigatorInfo.setMaxSanity(9);
        investigatorInfo.setLocationId(LocationId.ARKHAM);
        investigatorInfo.setStats(4, 1, 3, 1, 3);
        investigatorInfo.setActionText("investigator.special.the_astronomer.action");
        investigatorInfo.setAbilityText("investigator.special.the_astronomer.ability");
        investigatorInfo.setQuote("Eleven seconds are missing.\nSomewhere, someone has spent them.");
        return investigatorInfo;
    }

    private static InvestigatorInfoImpl createTheEntertainer() {
        InvestigatorInfoImpl investigatorInfo = new InvestigatorInfoImpl();
        investigatorInfo.setInvestigatorId(InvestigatorId.THE_ENTERTAINER);
        investigatorInfo.setInvestigatorName("Odette Baptiste");
        investigatorInfo.setMaxHealth(4);
        investigatorInfo.setMaxSanity(6);
        investigatorInfo.setLocationId(LocationId.SPACE_20);
        investigatorInfo.setStats(4, 4, 2, 1, 3);
        investigatorInfo.setActionText("investigator.special.the_entertainer.action");
        investigatorInfo.setAbilityText("investigator.special.the_entertainer.ability");
        investigatorInfo.setQuote("I stopped singing a minute ago.\nWho taught the audience that verse?");
        return investigatorInfo;
    }

    private static InvestigatorInfoImpl createSoldier() {
        InvestigatorInfoImpl investigatorInfo = new InvestigatorInfoImpl();
        investigatorInfo.setInvestigatorId(InvestigatorId.THE_SOLDIER);
        investigatorInfo.setInvestigatorName("Victor Hale");
        investigatorInfo.setMaxHealth(10);
        investigatorInfo.setMaxSanity(4);
        investigatorInfo.setLocationId(LocationId.SPACE_14);
        investigatorInfo.setStats(1, 1, 3, 4, 3);
        investigatorInfo.setActionText("investigator.special.the_soldier.action");
        investigatorInfo.setAbilityText("investigator.special.the_soldier.ability");
        investigatorInfo.setQuote("The names on these uniforms\nbelong to people I can still warn.");
        return investigatorInfo;
    }

    private static InvestigatorInfoImpl createSailor() {
        InvestigatorInfoImpl investigatorInfo = new InvestigatorInfoImpl();
        investigatorInfo.setInvestigatorId(InvestigatorId.THE_SAILOR);
        investigatorInfo.setInvestigatorName("Jonas Beckett");
        investigatorInfo.setMaxHealth(8);
        investigatorInfo.setMaxSanity(6);
        investigatorInfo.setLocationId(LocationId.SYDNEY);
        investigatorInfo.setStats(1, 2, 3, 4, 2);
        investigatorInfo.setActionText("investigator.special.the_sailor.action");
        investigatorInfo.setAbilityText("investigator.special.the_sailor.ability");
        investigatorInfo.setQuote("A logbook doesn't bury my crew.\nBring her about.");
        return investigatorInfo;
    }

    private static InvestigatorInfoImpl createPolitician() {
        InvestigatorInfoImpl investigatorInfo = new InvestigatorInfoImpl();
        investigatorInfo.setInvestigatorId(InvestigatorId.THE_POLITICIAN);
        investigatorInfo.setInvestigatorName("Alderman Roland Price");
        investigatorInfo.setLocationId(LocationId.SAN_FRANCISCO);
        investigatorInfo.setMaxHealth(4);
        investigatorInfo.setMaxSanity(6);
        investigatorInfo.setStats(2, 5, 2, 2, 3);
        investigatorInfo.setActionText("investigator.special.the_politician.action");
        investigatorInfo.setAbilityText("investigator.special.the_politician.ability");
        investigatorInfo.setQuote("Before we approve the demolition,\nI want every resident accounted for.");
        return investigatorInfo;
    }

    private static InvestigatorInfoImpl createPsychic() {
        InvestigatorInfoImpl investigatorInfo = new InvestigatorInfoImpl();
        investigatorInfo.setInvestigatorId(InvestigatorId.THE_PSYCHIC);
        investigatorInfo.setInvestigatorName("Lenora Wren");
        investigatorInfo.setLocationId(LocationId.SPACE_5);
        investigatorInfo.setMaxHealth(4);
        investigatorInfo.setMaxSanity(6);
        investigatorInfo.setStats(5, 2, 3, 1, 3);
        investigatorInfo.setActionText("investigator.special.the_psychic.action");
        investigatorInfo.setAbilityText("investigator.special.the_psychic.ability");
        investigatorInfo.setQuote("This glove remembers a door.\nIts owner must never open it.");
        return investigatorInfo;
    }

    private static InvestigatorInfoImpl createExConvict() {
        InvestigatorInfoImpl investigatorInfo = new InvestigatorInfoImpl();
        investigatorInfo.setInvestigatorId(InvestigatorId.THE_EX_CONVICT);
        investigatorInfo.setInvestigatorName("Ned \"Latch\" Doran");
        investigatorInfo.setLocationId(LocationId.BUENOS_AIRES);
        investigatorInfo.setMaxHealth(9);
        investigatorInfo.setMaxSanity(5);
        investigatorInfo.setStats(1, 2, 2, 4, 3);
        investigatorInfo.setActionText("investigator.special.the_ex_convict.action");
        investigatorInfo.setAbilityText("investigator.special.the_ex_convict.ability");
        investigatorInfo.setQuote("I've worked on both sides of a lock.\nThis one is holding something in.");
        return investigatorInfo;
    }

    private static InvestigatorInfoImpl createBountyHunter() {
        InvestigatorInfoImpl investigatorInfo = new InvestigatorInfoImpl();
        investigatorInfo.setInvestigatorId(InvestigatorId.THE_BOUNTY_HUNTER);
        investigatorInfo.setInvestigatorName("Caleb Stroud");
        investigatorInfo.setMaxHealth(6);
        investigatorInfo.setLocationId(LocationId.SPACE_7);
        investigatorInfo.setMaxSanity(4);
        investigatorInfo.setStats(1, 2, 4, 4, 3);
        investigatorInfo.setActionText("investigator.special.the_bounty_hunter.action");
        investigatorInfo.setAbilityText("investigator.special.the_bounty_hunter.ability");
        investigatorInfo.setQuote("The contract said bring him back.\nIt didn't say hand him over.");
        return investigatorInfo;
    }

    public static void initSelectedInvestigators(List<InvestigatorWrite> selectedInvestigators, InvestigatorInfo[] investigatorInfo) {
        for (int i = 0; i < investigatorInfo.length; i++) {
            InvestigatorWrite investigator = selectedInvestigators.get(i);
            investigator.setInfo(investigatorInfo[i]);
            investigator.setCurrentHealth(investigatorInfo[i].getMaxHealth());
            investigator.setCurrentSanity(investigatorInfo[i].getMaxSanity());
            investigator.setCurrentLocationId(investigatorInfo[i].getLocationId());
            if (investigatorInfo[i].getInvestigatorId() == InvestigatorId.THE_NUN
                    || investigatorInfo[i].getInvestigatorId() == InvestigatorId.THE_DILETTANTE) {
                investigator.setShipTickets(1);
            }
        }
    }

    public static void removeFromAvailable(InvestigatorInfo[] selected, List<? extends InvestigatorInfo> availableInvestigators) {
        for (InvestigatorInfo info : selected) {
            availableInvestigators.remove(info);
        }
    }

    public static List<InvestigatorWrite> initWithPlayers(int players) {
        LinkedList<InvestigatorWrite> result = new LinkedList<>();
        for (int i = 0; i < players; i++) {
            result.add(new Investigator());
        }
        return result;
    }

    public static class InvestigatorInfoImpl implements InvestigatorInfo {

        private InvestigatorId investigatorId;
        private String investigatorName;
        private int maxHealth;
        private int maxSanity;
        private HashMap<Stat, Integer> statMap = new HashMap<>();
        private LocationId locationId;
        private String actionText;
        private String abilityText;
        private String quote;
        private String bio;

        public InvestigatorId getInvestigatorId() {
            return investigatorId;
        }

        void setInvestigatorId(InvestigatorId investigatorId) {
            this.investigatorId = investigatorId;
        }

        @Override
        public String getInvestigatorName() {
            return investigatorName;
        }

        void setInvestigatorName(String investigatorName) {
            this.investigatorName = investigatorName;
        }

        @Override
        public int getMaxHealth() {
            return maxHealth;
        }

        void setMaxHealth(int maxHealth) {
            this.maxHealth = maxHealth;
        }

        @Override
        public LocationId getLocationId() {
            return locationId;
        }

        public void setLocationId(LocationId locationId) {
            this.locationId = locationId;
        }

        @Override
        public int getMaxSanity() {
            return maxSanity;
        }

        void setMaxSanity(int maxSanity) {
            this.maxSanity = maxSanity;
        }

        void setStats(int lore, int influence, int observation, int strength, int will) {
            statMap.put(Stat.LORE, lore);
            statMap.put(Stat.INFLUENCE, influence);
            statMap.put(Stat.OBSERVATION, observation);
            statMap.put(Stat.STRENGTH, strength);
            statMap.put(Stat.WILL, will);
        }

        @Override
        public int getBaseStat(Stat stat) {
            return statMap.get(stat);
        }

        @Override
        public String getActionText() {
            return actionText;
        }

        public void setActionText(String actionText) {
            this.actionText = actionText;
        }

        @Override
        public String getAbilityText() {
            return abilityText;
        }

        public void setAbilityText(String abilityText) {
            this.abilityText = abilityText;
        }

        @Override
        public String toString() {
            return investigatorId.toString();
        }

        @Override
        public String getQuote() {
            return quote;
        }

        public void setQuote(String quote) {
            this.quote = quote;
        }

        @Override
        public String getBio() {
            return bio;
        }

        public void setBio(String bio) {
            this.bio = bio;
        }
    }
}
