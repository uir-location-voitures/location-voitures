<%@ include file="/WEB-INF/jsp/commun/taglibs.jspf" %>
<c:set var="titre" value="Paramètres"/>
<%@ include file="/WEB-INF/jsp/commun/entete.jspf" %>
<h1>Paramètres de l'agence</h1>
<div class="carte" style="max-width:560px">
    <form method="post" action="${ctx}/admin/enregistrerParametres">
        <div class="champ"><label>Taux de TVA (0.20 = 20 %)</label>
            <input name="tauxTva" value="<c:out value='${tauxTva}'/>" required></div>
        <div class="champ"><label>Majoration des jours de retard (0.50 = jour facturé 150 %)</label>
            <input name="tauxPenaliteRetard" value="<c:out value='${tauxPenaliteRetard}'/>" required></div>
        <div class="champ"><label>Délai de grâce pour venir chercher le véhicule (jours)</label>
            <input type="number" min="0" max="7" name="delaiGrace" value="<c:out value='${delaiGrace}'/>" required></div>
        <div class="champ"><label>Réservations en cours maximum par client</label>
            <input type="number" min="1" max="10" name="maxReservationsEnCours" value="<c:out value='${maxReservationsEnCours}'/>" required></div>
        <button type="submit">Enregistrer</button>
    </form>
</div>
<%@ include file="/WEB-INF/jsp/commun/pied.jspf" %>
