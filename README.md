# Open Api and Swagger UI

Like any other exercise its current usage is limited through the UNI VPN.

REST-Webservice is used for Speakers and Speeches. There was an early decision made where members of the parliament are called speakers.
They are equal even if they dont have a speech they are as a class a Speaker.(Which is factually not incorrect).

We use data from the PPRUtilities.

## packages
We use the org.texttechnologylab.ppr.badan and all its packages and classes.

### Main

starts the parliament service and the webserver

### rest:
RestHnadler takes care of the differen routes, filters, Errors and OpenAPI annotation.(Swagger)

### exception
NotFoundException(404) and InvalidInputException(400)

###Einrichtung 
No login required
Pre chosen Port = 7070
Start over Main
Class diagram .tex as well as PDF are there.

## URLs
API: http://localhost:7070/speakers und http://localhost:7070/speeches

Swagger UI: http://localhost:7070/swagger

OpenAPI-Spezifikation: http://localhost:7070/openapi

# Routen
Alle Routen sind GET, es wird nur gelesen.

| Route | Parameter | Antwort |
|---|---|---|
| /speakers | party, name, limit | 200 Liste nach Nachname/Vorname · 400 |
| /speakers/{id} | id, z. B. 11000756 | 200 Abgeordneter · 404 |
| /speeches | speaker, wp, limit | 200 Liste, neueste zuerst · 400 |
| /speeches/{id} | id, z. B. ID2111201000 | 200 Rede · 404 |

## Filter
party -> political party

name -> part of he first or family name in this case case insensitive

wp -> wahlperiode

limit -> how many hits a request is allowed to show Standard was seen as 300
and 1000 is the limit

## Designdecisions

1.) Database entry only through the parliamentservice (given through the exercise)
2.) Factory as the main entry point and only entry point
3.) Date is translated in europe and berlin
4.) unchecked exception for 404 400.
5.) DateofDeath was taken over due to a misconception of the database too late
6.) No shemata is being used for the OPEN API annotations this leads to...
7.) OpenAPI uses automaticaly from the @OpenApi-Annotation generated. The shematas from Swagger are straight from the interface
of the library and because of that show the getters of the interface not from my JSON-Key.
