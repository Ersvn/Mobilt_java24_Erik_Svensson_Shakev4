## Rapport

I min app använder jag två sensorer: Gyroskop och Linear Acceleration. 
Data samlas in via `SensorManager` och uppdateras i `onSensorChanged()`. 
Värdena för x, y, z hämtas och visas i textfältet beroende på vilken sensor som är vald med ToggleButton,  
en Switch används för att slå på eller av smoothing (ett enkelt low-pass filter) som gör datan lite jämnare. 
Med SeekBar kan man justera ett threshold, alltså gränsen för när en rörelse ska räknas som “för stark”. 
När threshold passeras triggas en Toast. Dessutom kopplas accelerometer-värdet till en knapp som byter färg (grön/gul/röd) 
beroende på hur mycket rörelse som känns.

# 
