                                           SLIP 1

Q.1 Write a Java Program to implement I/O Decorator for converting uppercase letters to lower case letters. 


1. Decorator Class (LowerCaseInputStream.java)

import java.io.FilterInputStream;
import java.io.IOException;
import java.io.InputStream;

public class LowerCaseInputStream extends FilterInputStream {

    // Constructor passes the InputStream to the superclass (FilterInputStream)
    public LowerCaseInputStream(InputStream in) {
        super(in);
    }

    // Override read() for single byte/character reading
    @Override
    public int read() throws IOException {
        int c = super.read();
        return (c == -1 ? c : Character.toLowerCase((char) c));
    }

    // Override read(byte[], int, int) for reading chunks/arrays of bytes
    @Override
    public int read(byte[] b, int offset, int len) throws IOException {
        int result = super.read(b, offset, len);
        for (int i = offset; i < offset + result; i++) {
            b[i] = (byte) Character.toLowerCase((char) b[i]);
        }
        return result;
    }
}


2. Driver / Main Class (DecoratorTest.java)

import java.io.BufferedInputStream;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;

public class DecoratorTest {
    public static void main(String[] args) {
        String sampleText = "HELLO WORLD! THIS IS A DECORATOR PATTERN EXAMPLE IN JAVA.";
        int c;

        try {
            // Wrap ByteArrayInputStream with BufferedInputStream, 
            // and then wrap that with our custom LowerCaseInputStream decorator
            InputStream in = new LowerCaseInputStream(
                                new BufferedInputStream(
                                    new ByteArrayInputStream(sampleText.getBytes())
                                )
                             );

            System.out.println("Original Text: " + sampleText);
            System.out.print("Decorated Output: ");

            while ((c = in.read()) >= 0) {
                System.out.print((char) c);
            }
            System.out.println();

            in.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}



Q.2 Write a program to sense the available networks using Arduino


Arduino Wi-Fi Network Scanner Code (for ESP8266 / NodeMCU)

#include <ESP8266WiFi.h>

void setup() {
  // Initialize Serial Monitor at 115200 baud rate
  Serial.begin(115200);
  Serial.println();

  // Set Wi-Fi to station mode and disconnect from any previously connected AP
  WiFi.mode(WIFI_STA);
  WiFi.disconnect();
  delay(100);

  Serial.println("Setup done. Starting Wi-Fi scan...");
}

void loop() {
  Serial.println("\nScanning for available networks...");

  // WiFi.scanNetworks() returns the number of networks found
  int n = WiFi.scanNetworks();
  Serial.println("Scan complete.");

  if (n == 0) {
    Serial.println("No networks found.");
  } else {
    Serial.print(n);
    Serial.println(" networks found:");

    for (int i = 0; i < n; ++i) {
      // Print SSID (Network Name) and RSSI (Signal Strength) for each network
      Serial.print(i + 1);
      Serial.print(": ");
      Serial.print(WiFi.SSID(i));
      Serial.print(" (");
      Serial.print(WiFi.RSSI(i));
      Serial.print(" dBm)");

      // Check if the network is open or password-protected
      Serial.println((WiFi.encryptionType(i) == ENC_TYPE_NONE) ? " [Open]" : " [Encrypted]");
      delay(10);
    }
  }

  // Wait 5 seconds before scanning again
  delay(5000);
}



Expected Serial Monitor Output

text
Setup done. Starting Wi-Fi scan...

Scanning for available networks...
Scan complete.
3 networks found:
1: College_WiFi (-54 dBm) [Encrypted]
2: Lab_Router_5G (-68 dBm) [Encrypted]
3: Guest_Network (-81 dBm) [Open]

_________________________________________________________________________________________________________________________________________________________-



                                     SLIP 2


Q.1 Write a Java Program to implement Singleton pattern for multithreading 

Complete Java Program (MultithreadSingleton.java)

class Singleton {
    // 1. Private volatile static instance to ensure visibility across threads
    private static volatile Singleton instance = null;

    // 2. Private constructor prevents instantiation from other classes
    private Singleton() {
        System.out.println("Singleton Instance Created by: " + Thread.currentThread().getName());
    }

    // 3. Public static method with Double-Checked Locking
    public static Singleton getInstance() {
        // First check (without locking) for performance
        if (instance == null) {
            // Lock on the class object so only one thread enters at a time
            synchronized (Singleton.class) {
                // Second check (inside synchronized block) to ensure instance is still null
                if (instance == null) {
                    instance = new Singleton();
                }
            }
        }
        return instance;
    }

    public void showMessage() {
        System.out.println("Accessed by " + Thread.currentThread().getName() + " | HashCode: " + this.hashCode());
    }
}

public class MultithreadSingleton {
    public static void main(String[] args) {
        // Create a Runnable task where each thread tries to get the Singleton instance
        Runnable task = () -> {
            Singleton s = Singleton.getInstance();
            s.showMessage();
        };

        // Create and start multiple threads simultaneously
        Thread t1 = new Thread(task, "Thread-1");
        Thread t2 = new Thread(task, "Thread-2");
        Thread t3 = new Thread(task, "Thread-3");

        t1.start();
        t2.start();
        t3.start();
    }
}


Expected Output

Singleton Instance Created by: Thread-1
Accessed by Thread-1 | HashCode: 1450495309
Accessed by Thread-3 | HashCode: 1450495309
Accessed by Thread-2 | HashCode: 1450495309


Q.2 Write a program to measure the distance using ultrasonic sensor and make LED blink using Arduino



Circuit Connections (Arduino Uno)

â€¢ Ultrasonic VCC â†’ 5V
â€¢ Ultrasonic GND â†’ GND
â€¢ Ultrasonic Trig â†’ Digital Pin 9
â€¢ Ultrasonic Echo â†’ Digital Pin 10
â€¢ LED Anode (+, longer leg) â†’ Digital Pin 13 (through a 220Î© resistor, or use the Arduino's built-in LED on Pin 13)
â€¢ LED Cathode (-, shorter leg) â†’ GND



Arduino Code (Ultrasonic_LED.ino)

// Define pins for Ultrasonic Sensor and LED
const int trigPin = 9;
const int echoPin = 10;
const int ledPin = 13;

// Variables to store pulse duration and calculated distance
long duration;
int distance;

void setup() {
  pinMode(trigPin, OUTPUT); // Sets the trigPin as an Output
  pinMode(echoPin, INPUT);  // Sets the echoPin as an Input
  pinMode(ledPin, OUTPUT);  // Sets the ledPin as an Output
  
  Serial.begin(9600);       // Starts the serial communication
}

void loop() {
  // 1. Clear the trigPin by setting it LOW
  digitalWrite(trigPin, LOW);
  delayMicroseconds(2);

  // 2. Trigger the sensor by setting trigPin HIGH for 10 microseconds
  digitalWrite(trigPin, HIGH);
  delayMicroseconds(10);
  digitalWrite(trigPin, LOW);

  // 3. Read the echoPin; pulseIn() returns the sound wave travel time in microseconds
  duration = pulseIn(echoPin, HIGH);

  // 4. Calculate the distance in centimeters
  // Speed of sound = 343 m/s = 0.034 cm/us. Divide by 2 for round-trip (go and return).
  distance = duration * 0.034 / 2;

  // 5. Print the distance on the Serial Monitor
  Serial.print("Distance: ");
  Serial.print(distance);
  Serial.println(" cm");

  // 6. Blink LED if an object is closer than 20 cm
  if (distance > 0 && distance <= 20) {
    digitalWrite(ledPin, HIGH); // Turn LED ON
    delay(200);                 // Wait 200ms
    digitalWrite(ledPin, LOW);  // Turn LED OFF
    delay(200);                 // Wait 200ms
  } else {
    digitalWrite(ledPin, LOW);  // Keep LED OFF if object is far
    delay(300);
  }
}


Expected Serial Monitor Output

Distance: 45 cm
Distance: 32 cm
Distance: 15 cm   <-- (LED starts blinking rapidly here)
Distance: 12 cm   <-- (LED continues blinking)

_______________________________________________________________________________________________________________________________________________________



                                                  SLIP 3


Q.1 Write a JAVA Program to implement built-in support (java.util.Observable) Weather station with members temperature, humidity, pressure and methods mesurmentsChanged(), setMesurment(), getTemperature(), getHumidity(), getPressure() 

Complete Java Program (WeatherStationTest.java)

import java.util.Observable;
import java.util.Observer;

// 1. Subject (Observable) Class
@SuppressWarnings("deprecation")
class WeatherData extends Observable {
    private float temperature;
    private float humidity;
    private float pressure;

    public WeatherData() {
    }

    // Notifies all registered observers when measurements change
    public void measurementsChanged() {
        setChanged();      // Marks this Observable object as having been changed
        notifyObservers(); // Calls update() on all registered Observers (Pull model)
    }

    // Updates weather measurements and triggers notification
    public void setMeasurements(float temperature, float humidity, float pressure) {
        this.temperature = temperature;
        this.humidity = humidity;
        this.pressure = pressure;
        measurementsChanged();
    }

    // Getter methods for Observers to pull state
    public float getTemperature() {
        return temperature;
    }

    public float getHumidity() {
        return humidity;
    }

    public float getPressure() {
        return pressure;
    }
}

// 2. Observer Class
@SuppressWarnings("deprecation")
class CurrentConditionsDisplay implements Observer {
    private float temperature;
    private float humidity;
    private float pressure;

    public CurrentConditionsDisplay(Observable observable) {
        // Register this display as an observer
        observable.addObserver(this);
    }

    @Override
    public void update(Observable obs, Object arg) {
        if (obs instanceof WeatherData) {
            WeatherData weatherData = (WeatherData) obs;
            this.temperature = weatherData.getTemperature();
            this.humidity = weatherData.getHumidity();
            this.pressure = weatherData.getPressure();
            display();
        }
    }

    public void display() {
        System.out.println("Current Conditions -> Temp: " + temperature + "Â°C | Humidity: " 
                           + humidity + "% | Pressure: " + pressure + " hPa");
    }
}

// 3. Main Driver Class
public class WeatherStationTest {
    public static void main(String[] args) {
        // Create the WeatherData (Observable) subject
        WeatherData weatherData = new WeatherData();

        // Create and register the Display (Observer)
        CurrentConditionsDisplay currentDisplay = new CurrentConditionsDisplay(weatherData);

        // Simulate new weather measurements
        System.out.println("Updating weather station readings...");
        weatherData.setMeasurements(28.5f, 65.0f, 1013.1f);
        weatherData.setMeasurements(30.2f, 70.5f, 1011.8f);
        weatherData.setMeasurements(26.0f, 82.0f, 1009.5f);
    }
}



Expected Output


Updating weather station readings...
Current Conditions -> Temp: 28.5Â°C | Humidity: 65.0% | Pressure: 1013.1 hPa
Current Conditions -> Temp: 30.2Â°C | Humidity: 70.5% | Pressure: 1011.8 hPa
Current Conditions -> Temp: 26.0Â°C | Humidity: 82.0% | Pressure: 1009.5 hPa


Q. 2 Write a program to detects the vibration of an object with sensor using Arduino.

Circuit Connections (Arduino Uno)
â€¢	SW-420 VCC â†’ 5V
â€¢	SW-420 GND â†’ GND
â€¢	SW-420 DO (Digital Out) â†’ Digital Pin 2
â€¢	LED Anode (+, longer leg) â†’ Digital Pin 13 (or use the Arduino's built-in LED on Pin 13)
â€¢	LED Cathode (-, shorter leg) â†’ GND

Arduino Code (Vibration_Detector.ino)

// Define pins for Vibration Sensor and LED
const int vibPin = 2;   // Digital output pin of SW-420 sensor
const int ledPin = 13;  // Built-in LED pin

void setup() {
  pinMode(vibPin, INPUT);   // Set vibration sensor pin as INPUT
  pinMode(ledPin, OUTPUT);  // Set LED pin as OUTPUT
  
  Serial.begin(9600);       // Initialize Serial Monitor
  Serial.println("Vibration Detection System Ready...");
}

void loop() {
  // Read the digital state from the vibration sensor
  int vibState = digitalRead(vibPin);

  // SW-420 outputs HIGH (1) when vibration is detected, and LOW (0) when steady
  if (vibState == HIGH) {
    Serial.println("ALERT: Vibration Detected!");
    digitalWrite(ledPin, HIGH); // Turn ON LED
    delay(300);                 // Keep LED ON briefly so it is clearly visible
  } else {
    Serial.println("Status: Steady (No vibration)");
    digitalWrite(ledPin, LOW);  // Turn OFF LED
  }

  delay(100); // Small delay for stability
}


Expected Serial Monitor Output

Vibration Detection System Ready...
Status: Steady (No vibration)
Status: Steady (No vibration)
ALERT: Vibration Detected!   <-- (LED turns ON when sensor is tapped or shaken)
Status: Steady (No vibration)

______________________________________________________________________________________________________________________________________________


                                                 SLIP 4


Q.1 Write a Java Program to implement Factory method for Pizza Store with createPizza(), orederPizza(), prepare(), Bake(), cut(), box(). Use this to create variety of pizzaâ€™s like NyStyleCheesePizza, ChicagoStyleCheesePizza etc.

Complete Java Program (PizzaStoreTest.java)

// 1. Abstract Product Class
abstract class Pizza {
    String name;

    public void prepare() {
        System.out.println("Preparing " + name);
    }

    public void bake() {
        System.out.println("Baking " + name + " for 25 minutes at 350Â°F");
    }

    public void cut() {
        System.out.println("Cutting " + name + " into diagonal slices");
    }

    public void box() {
        System.out.println("Placing " + name + " in official PizzaStore box");
    }

    public String getName() {
        return name;
    }
}

// 2. Concrete Product Classes (NY Style)
class NYStyleCheesePizza extends Pizza {
    public NYStyleCheesePizza() {
        name = "NY Style Sauce and Cheese Pizza (Thin Crust)";
    }
}

class NYStyleVeggiePizza extends Pizza {
    public NYStyleVeggiePizza() {
        name = "NY Style Veggie Pizza (Thin Crust)";
    }
}

// 3. Concrete Product Classes (Chicago Style)
class ChicagoStyleCheesePizza extends Pizza {
    public ChicagoStyleCheesePizza() {
        name = "Chicago Style Deep Dish Cheese Pizza";
    }

    // Overriding cut() specific to Chicago style
    @Override
    public void cut() {
        System.out.println("Cutting " + name + " into square slices");
    }
}

class ChicagoStyleVeggiePizza extends Pizza {
    public ChicagoStyleVeggiePizza() {
        name = "Chicago Style Deep Dish Veggie Pizza";
    }

    @Override
    public void cut() {
        System.out.println("Cutting " + name + " into square slices");
    }
}

// 4. Abstract Creator Class
abstract class PizzaStore {

    // Template/Workflow method using the Factory Method
    public Pizza orderPizza(String type) {
        Pizza pizza;

        // Calls the factory method implemented by subclasses
        pizza = createPizza(type);

        if (pizza != null) {
            pizza.prepare();
            pizza.bake();
            pizza.cut();
            pizza.box();
        } else {
            System.out.println("Sorry, that pizza type is not available.");
        }

        return pizza;
    }

    // Factory Method: Subclasses decide which Pizza class to instantiate
    protected abstract Pizza createPizza(String type);
}

// 5. Concrete Creator Classes
class NYPizzaStore extends PizzaStore {
    @Override
    protected Pizza createPizza(String type) {
        if (type.equalsIgnoreCase("cheese")) {
            return new NYStyleCheesePizza();
        } else if (type.equalsIgnoreCase("veggie")) {
            return new NYStyleVeggiePizza();
        }
        return null;
    }
}

class ChicagoPizzaStore extends PizzaStore {
    @Override
    protected Pizza createPizza(String type) {
        if (type.equalsIgnoreCase("cheese")) {
            return new ChicagoStyleCheesePizza();
        } else if (type.equalsIgnoreCase("veggie")) {
            return new ChicagoStyleVeggiePizza();
        }
        return null;
    }
}

// 6. Main Driver Class
public class PizzaStoreTest {
    public static void main(String[] args) {
        PizzaStore nyStore = new NYPizzaStore();
        PizzaStore chicagoStore = new ChicagoPizzaStore();

        System.out.println("--- Ordering NY Style Cheese Pizza ---");
        Pizza pizza1 = nyStore.orderPizza("cheese");
        System.out.println("Ethan ordered a " + pizza1.getName() + "\n");

        System.out.println("--- Ordering Chicago Style Cheese Pizza ---");
        Pizza pizza2 = chicagoStore.orderPizza("cheese");
        System.out.println("Joel ordered a " + pizza2.getName());
    }
}


Expected Output

--- Ordering NY Style Cheese Pizza ---
Preparing NY Style Sauce and Cheese Pizza (Thin Crust)
Baking NY Style Sauce and Cheese Pizza (Thin Crust) for 25 minutes at 350Â°F
Cutting NY Style Sauce and Cheese Pizza (Thin Crust) into diagonal slices
Placing NY Style Sauce and Cheese Pizza (Thin Crust) in official PizzaStore box
Ethan ordered a NY Style Sauce and Cheese Pizza (Thin Crust)

--- Ordering Chicago Style Cheese Pizza ---
Preparing Chicago Style Deep Dish Cheese Pizza
Baking Chicago Style Deep Dish Cheese Pizza for 25 minutes at 350Â°F
Cutting Chicago Style Deep Dish Cheese Pizza into square slices
Placing Chicago Style Deep Dish Cheese Pizza in official PizzaStore box
Joel ordered a Chicago Style Deep Dish Cheese Pizza


Q.2 Write a program to sense a finger when it is placed on the board Arduino.



Circuit Connections (Arduino Uno)

â€¢ Touch Sensor VCC â†’ 5V
â€¢ Touch Sensor GND â†’ GND
â€¢ Touch Sensor SIG / OUT â†’ Digital Pin 2
â€¢ LED Anode (+, longer leg) â†’ Digital Pin 13 (or use the Arduino's built-in LED on Pin 13)
â€¢ LED Cathode (-, shorter leg) â†’ GND

Arduino Code (Finger_Touch_Sensor.ino)

// Define pins for Touch Sensor and LED
const int touchPin = 2;  // SIG / OUT pin of TTP223 Capacitive Touch Sensor
const int ledPin = 13;   // Built-in LED pin

void setup() {
  pinMode(touchPin, INPUT);   // Set touch sensor pin as INPUT
  pinMode(ledPin, OUTPUT);    // Set LED pin as OUTPUT
  
  Serial.begin(9600);         // Initialize Serial Monitor
  Serial.println("Touch Sensor Ready. Place your finger on the pad...");
}

void loop() {
  // Read the digital state of the touch sensor
  int touchState = digitalRead(touchPin);

  // TTP223 outputs HIGH (1) when a finger touches the board, and LOW (0) otherwise
  if (touchState == HIGH) {
    Serial.println("Finger Detected! (Touched)");
    digitalWrite(ledPin, HIGH); // Turn ON LED
  } else {
    Serial.println("No Finger Detected");
    digitalWrite(ledPin, LOW);  // Turn OFF LED
  }

  delay(200); // Short delay for readable Serial output
}


Expected Serial Monitor Output

Touch Sensor Ready. Place your finger on the pad...
No Finger Detected
No Finger Detected
Finger Detected! (Touched)   <-- (LED turns ON while finger stays on the pad)
Finger Detected! (Touched)
No Finger Detected

_____________________________________________________________________________________________________________________________________________________________



                                   SLIP 5

Q.1 Write a Java Program to implement Adapter pattern for Enumeration iterator 


Complete Java Program (EnumerationIteratorTest.java)

import java.util.Arrays;
import java.util.Enumeration;
import java.util.Iterator;
import java.util.Vector;

// 1. Adapter Class: Implements Target (Iterator) and wraps Adaptee (Enumeration)
class EnumerationIterator implements Iterator<Object> {
    private Enumeration<?> enumeration;

    // Constructor receives the Enumeration object to be adapted
    public EnumerationIterator(Enumeration<?> enumeration) {
        this.enumeration = enumeration;
    }

    // Maps Iterator's hasNext() to Enumeration's hasMoreElements()
    @Override
    public boolean hasNext() {
        return enumeration.hasMoreElements();
    }

    // Maps Iterator's next() to Enumeration's nextElement()
    @Override
    public Object next() {
        return enumeration.nextElement();
    }

    // Enumeration is read-only and does not support remove(), 
    // so we throw UnsupportedOperationException as per Java API standards
    @Override
    public void remove() {
        throw new UnsupportedOperationException("Remove operation is not supported by Enumeration");
    }
}

// 2. Client / Driver Class
public class EnumerationIteratorTest {
    public static void main(String[] args) {
        // Legacy collection (Vector) that provides an Enumeration
        Vector<String> legacyVector = new Vector<>(Arrays.asList("Java", "Python", "C++", "Arduino"));

        // Obtain the legacy Enumeration (Adaptee)
        Enumeration<String> enumeration = legacyVector.elements();

        // Wrap the Enumeration inside our Adapter so it can be used as an Iterator (Target)
        Iterator<Object> iterator = new EnumerationIterator(enumeration);

        System.out.println("Iterating through legacy Vector using Iterator interface:");
        while (iterator.hasNext()) {
            System.out.println("- " + iterator.next());
        }
    }
}


Expected Output

Iterating through legacy Vector using Iterator interface:
- Java
- Python
- C++
- Arduino


Q.2 Write a program to connect with the available Wi-Fi using Arduino.

Arduino Wi-Fi Connection Code (for ESP8266 / NodeMCU)

#include <ESP8266WiFi.h>

// Replace with your network credentials (e.g., mobile hotspot or lab router)
const char* ssid = "Your_WiFi_Name";
const char* password = "Your_WiFi_Password";

void setup() {
  // Initialize Serial Monitor at 115200 baud rate
  Serial.begin(115200);
  delay(100);

  Serial.println();
  Serial.print("Connecting to Wi-Fi network: ");
  Serial.println(ssid);

  // Set Wi-Fi to Station (Client) mode
  WiFi.mode(WIFI_STA);

  // Start connecting to the Wi-Fi network
  WiFi.begin(ssid, password);

  // Wait until the connection is established
  while (WiFi.status() != WL_CONNECTED) {
    delay(500);
    Serial.print(".");
  }

  // Connection successful
  Serial.println("\nWi-Fi Connected successfully!");
  Serial.print("Assigned IP Address: ");
  Serial.println(WiFi.localIP());
  Serial.print("Signal Strength (RSSI): ");
  Serial.print(WiFi.RSSI());
  Serial.println(" dBm");
}

void loop() {
  // You can verify connection status continuously if needed
  if (WiFi.status() != WL_CONNECTED) {
    Serial.println("Connection lost! Reconnecting...");
    WiFi.begin(ssid, password);
    delay(5000);
  }
}



Expected Serial Monitor Output


Connecting to Wi-Fi network: Lab_WiFi
......
Wi-Fi Connected successfully!
Assigned IP Address: 192.168.43.105
Signal Strength (RSSI): -52 dBm

__________________________________________________________________________________________________________________________________________________________



                                         SLIP 6


Q.1 Write a Java Program to implement command pattern to test Remote Control 

Complete Java Program (RemoteControlTest.java)

// 1. Command Interface
interface Command {
    void execute();
}

// 2. Receiver Class 1: Light
class Light {
    private String location;

    public Light(String location) {
        this.location = location;
    }

    public void on() {
        System.out.println(location + " Light is ON");
    }

    public void off() {
        System.out.println(location + " Light is OFF");
    }
}

// 3. Receiver Class 2: Ceiling Fan
class CeilingFan {
    private String location;

    public CeilingFan(String location) {
        this.location = location;
    }

    public void high() {
        System.out.println(location + " Ceiling Fan is ON (High Speed)");
    }

    public void off() {
        System.out.println(location + " Ceiling Fan is OFF");
    }
}

// 4. Concrete Command Classes
class LightOnCommand implements Command {
    private Light light;

    public LightOnCommand(Light light) {
        this.light = light;
    }

    @Override
    public void execute() {
        light.on();
    }
}

class LightOffCommand implements Command {
    private Light light;

    public LightOffCommand(Light light) {
        this.light = light;
    }

    @Override
    public void execute() {
        light.off();
    }
}

class CeilingFanOnCommand implements Command {
    private CeilingFan fan;

    public CeilingFanOnCommand(CeilingFan fan) {
        this.fan = fan;
    }

    @Override
    public void execute() {
        fan.high();
    }
}

class CeilingFanOffCommand implements Command {
    private CeilingFan fan;

    public CeilingFanOffCommand(CeilingFan fan) {
        this.fan = fan;
    }

    @Override
    public void execute() {
        fan.off();
    }
}

// Null Object Command (avoids null checks for unassigned remote slots)
class NoCommand implements Command {
    @Override
    public void execute() {
        System.out.println("No command assigned to this button.");
    }
}

// 5. Invoker Class: Remote Control
class RemoteControl {
    private Command[] onCommands;
    private Command[] offCommands;

    public RemoteControl() {
        onCommands = new Command[2];
        offCommands = new Command[2];

        Command noCommand = new NoCommand();
        for (int i = 0; i < 2; i++) {
            onCommands[i] = noCommand;
            offCommands[i] = noCommand;
        }
    }

    public void setCommand(int slot, Command onCommand, Command offCommand) {
        onCommands[slot] = onCommand;
        offCommands[slot] = offCommand;
    }

    public void onButtonWasPushed(int slot) {
        onCommands[slot].execute();
    }

    public void offButtonWasPushed(int slot) {
        offCommands[slot].execute();
    }
}

// 6. Client / Driver Class
public class RemoteControlTest {
    public static void main(String[] args) {
        // Create Invoker
        RemoteControl remote = new RemoteControl();

        // Create Receivers
        Light livingRoomLight = new Light("Living Room");
        CeilingFan bedroomFan = new CeilingFan("Bedroom");

        // Create Command objects bound to Receivers
        LightOnCommand livingRoomLightOn = new LightOnCommand(livingRoomLight);
        LightOffCommand livingRoomLightOff = new LightOffCommand(livingRoomLight);
        CeilingFanOnCommand bedroomFanOn = new CeilingFanOnCommand(bedroomFan);
        CeilingFanOffCommand bedroomFanOff = new CeilingFanOffCommand(bedroomFan);

        // Load commands into remote slots
        remote.setCommand(0, livingRoomLightOn, livingRoomLightOff);
        remote.setCommand(1, bedroomFanOn, bedroomFanOff);

        // Simulate pressing remote buttons
        System.out.println("--- Testing Remote Control ---");
        remote.onButtonWasPushed(0);
        remote.offButtonWasPushed(0);
        remote.onButtonWasPushed(1);
        remote.offButtonWasPushed(1);
    }
}


Expected Output

--- Testing Remote Control ---
Living Room Light is ON
Living Room Light is OFF
Bedroom Ceiling Fan is ON (High Speed)
Bedroom Ceiling Fan is OFF


Q.2 Write a program to get temperature notification using Arduino.



Circuit Connections (Arduino Uno)

â€¢ LM35 Pin 1 (VCC / Left pin, flat face towards you) â†’ 5V
â€¢ LM35 Pin 2 (Vout / Middle pin) â†’ Analog Pin A0
â€¢ LM35 Pin 3 (GND / Right pin) â†’ GND
â€¢ LED / Buzzer (+) â†’ Digital Pin 13 (through a 220Î© resistor for LED)
â€¢ LED / Buzzer (-) â†’ GND

Arduino Code (Temperature_Notification.ino)

// Define pins for LM35 Temperature Sensor and Notification LED/Buzzer
const int tempPin = A0;     // Analog pin connected to LM35 Vout
const int alertPin = 13;    // Digital pin for LED / Buzzer notification
const float threshold = 30.0; // Temperature threshold in Celsius for alert

void setup() {
  pinMode(alertPin, OUTPUT);
  Serial.begin(9600);
  Serial.println("Temperature Monitoring & Notification System Started...");
}

void loop() {
  // 1. Read raw analog value (0 to 1023) from LM35
  int rawValue = analogRead(tempPin);

  // 2. Convert raw value to voltage in millivolts (5000 mV = 5V reference)
  float milliVolts = (rawValue / 1024.0) * 5000.0;

  // 3. LM35 outputs 10 mV per 1Â°C
  float temperatureC = milliVolts / 10.0;

  // 4. Print current temperature to Serial Monitor
  Serial.print("Current Temperature: ");
  Serial.print(temperatureC);
  Serial.println(" Â°C");

  // 5. Check threshold and trigger notification
  if (temperatureC > threshold) {
    Serial.println("NOTIFICATION: High Temperature Alert! Threshold exceeded!");
    digitalWrite(alertPin, HIGH); // Turn ON LED / Buzzer
  } else {
    digitalWrite(alertPin, LOW);  // Keep LED / Buzzer OFF
  }

  delay(1000); // Wait 1 second before next reading
}


Expected Serial Monitor Output

Temperature Monitoring & Notification System Started...
Current Temperature: 27.34 Â°C
Current Temperature: 28.81 Â°C
Current Temperature: 32.23 Â°C
NOTIFICATION: High Temperature Alert! Threshold exceeded!


__________________________________________________________________________________________________________________________________________________________



                                         SLIP 7


Q.1 Write a Java Program to implement undo command to test Ceiling fan.


Complete Java Program (CeilingFanUndoTest.java)

// 1. Command Interface with execute() and undo()
interface Command {
    void execute();
    void undo();
}

// 2. Receiver Class: CeilingFan with multiple speed states
class CeilingFan {
    public static final int HIGH = 3;
    public static final int MEDIUM = 2;
    public static final int LOW = 1;
    public static final int OFF = 0;

    private String location;
    private int speed;

    public CeilingFan(String location) {
        this.location = location;
        this.speed = OFF; // Default state is OFF
    }

    public void high() {
        speed = HIGH;
        System.out.println(location + " Ceiling Fan is on HIGH");
    }

    public void medium() {
        speed = MEDIUM;
        System.out.println(location + " Ceiling Fan is on MEDIUM");
    }

    public void low() {
        speed = LOW;
        System.out.println(location + " Ceiling Fan is on LOW");
    }

    public void off() {
        speed = OFF;
        System.out.println(location + " Ceiling Fan is OFF");
    }

    public int getSpeed() {
        return speed;
    }
}

// 3. Concrete Command: CeilingFanHighCommand
class CeilingFanHighCommand implements Command {
    private CeilingFan ceilingFan;
    private int prevSpeed; // Stores previous state for undo

    public CeilingFanHighCommand(CeilingFan ceilingFan) {
        this.ceilingFan = ceilingFan;
    }

    @Override
    public void execute() {
        prevSpeed = ceilingFan.getSpeed(); // Save state before changing
        ceilingFan.high();
    }

    @Override
    public void undo() {
        restoreSpeed(ceilingFan, prevSpeed);
    }

    // Helper to restore previous speed
    static void restoreSpeed(CeilingFan fan, int prevSpeed) {
        switch (prevSpeed) {
            case CeilingFan.HIGH:   fan.high(); break;
            case CeilingFan.MEDIUM: fan.medium(); break;
            case CeilingFan.LOW:    fan.low(); break;
            default:                fan.off(); break;
        }
    }
}

// 4. Concrete Command: CeilingFanMediumCommand
class CeilingFanMediumCommand implements Command {
    private CeilingFan ceilingFan;
    private int prevSpeed;

    public CeilingFanMediumCommand(CeilingFan ceilingFan) {
        this.ceilingFan = ceilingFan;
    }

    @Override
    public void execute() {
        prevSpeed = ceilingFan.getSpeed();
        ceilingFan.medium();
    }

    @Override
    public void undo() {
        CeilingFanHighCommand.restoreSpeed(ceilingFan, prevSpeed);
    }
}

// 5. Concrete Command: CeilingFanOffCommand
class CeilingFanOffCommand implements Command {
    private CeilingFan ceilingFan;
    private int prevSpeed;

    public CeilingFanOffCommand(CeilingFan ceilingFan) {
        this.ceilingFan = ceilingFan;
    }

    @Override
    public void execute() {
        prevSpeed = ceilingFan.getSpeed();
        ceilingFan.off();
    }

    @Override
    public void undo() {
        CeilingFanHighCommand.restoreSpeed(ceilingFan, prevSpeed);
    }
}

// Null Object Command
class NoCommand implements Command {
    @Override
    public void execute() {}

    @Override
    public void undo() {}
}

// 6. Invoker Class: RemoteControl with Undo tracking
class RemoteControlWithUndo {
    private Command[] onCommands;
    private Command[] offCommands;
    private Command undoCommand; // Tracks the last executed command

    public RemoteControlWithUndo() {
        onCommands = new Command[2];
        offCommands = new Command[2];

        Command noCommand = new NoCommand();
        for (int i = 0; i < 2; i++) {
            onCommands[i] = noCommand;
            offCommands[i] = noCommand;
        }
        undoCommand = noCommand;
    }

    public void setCommand(int slot, Command onCommand, Command offCommand) {
        onCommands[slot] = onCommand;
        offCommands[slot] = offCommand;
    }

    public void onButtonWasPushed(int slot) {
        onCommands[slot].execute();
        undoCommand = onCommands[slot]; // Save reference for undo
    }

    public void offButtonWasPushed(int slot) {
        offCommands[slot].execute();
        undoCommand = offCommands[slot]; // Save reference for undo
    }

    public void undoButtonWasPushed() {
        System.out.print("[UNDO pressed] -> ");
        undoCommand.undo();
    }
}

// 7. Main Driver Class
public class CeilingFanUndoTest {
    public static void main(String[] args) {
        RemoteControlWithUndo remote = new RemoteControlWithUndo();
        CeilingFan livingRoomFan = new CeilingFan("Living Room");

        // Create commands
        CeilingFanMediumCommand fanMedium = new CeilingFanMediumCommand(livingRoomFan);
        CeilingFanHighCommand fanHigh = new CeilingFanHighCommand(livingRoomFan);
        CeilingFanOffCommand fanOff = new CeilingFanOffCommand(livingRoomFan);

        // Slot 0: Medium / Off | Slot 1: High / Off
        remote.setCommand(0, fanMedium, fanOff);
        remote.setCommand(1, fanHigh, fanOff);

        // Step 1: Turn fan to MEDIUM, then turn OFF, then UNDO (should return to MEDIUM)
        remote.onButtonWasPushed(0);
        remote.offButtonWasPushed(0);
        remote.undoButtonWasPushed();

        System.out.println();

        // Step 2: Turn fan to HIGH, then UNDO (should return to MEDIUM)
        remote.onButtonWasPushed(1);
        remote.undoButtonWasPushed();
    }
}


Expected Output

Living Room Ceiling Fan is on MEDIUM
Living Room Ceiling Fan is OFF
UNDO pressed
Living Room Ceiling Fan is on MEDIUM
Living Room Ceiling Fan is on HIGH
UNDO pressed
Living Room Ceiling Fan is on MEDIUM



Q2. Write a program for LDR to vary the light intensity of LED using Arduino.



Circuit Connections (Arduino Uno)

â€¢ LDR Voltage Divider:
	â€¢ One leg of LDR â†’ 5V
	â€¢ Second leg of LDR â†’ Analog Pin A0 AND one leg of a 10kÎ© resistor
	â€¢ Second leg of 10kÎ© resistor â†’ GND
â€¢ LED (PWM Pin):
	â€¢ LED Anode (+, longer leg) â†’ PWM Digital Pin 9 (marked with ~9) through a 220Î© resistor
	â€¢ LED Cathode (-, shorter leg) â†’ GND


Arduino Code (LDR_LED_Brightness.ino)


// Define pins for LDR and PWM LED
const int ldrPin = A0;  // Analog input pin connected to LDR voltage divider
const int ledPin = 9;   // PWM output pin (~9) connected to LED

void setup() {
  pinMode(ledPin, OUTPUT);
  Serial.begin(9600);
  Serial.println("LDR Automatic LED Brightness Control Started...");
}

void loop() {
  // 1. Read raw analog light value from LDR (0 = dark, 1023 = bright)
  int ldrValue = analogRead(ldrPin);

  // 2. Map the 10-bit analog input (0-1023) to 8-bit PWM output (255-0)
  // Inverse mapping (255 to 0) makes LED brighter as room gets darker (like a smart street light)
  int brightness = map(ldrValue, 0, 1023, 255, 0);

  // Constrain value strictly between 0 and 255 for safety
  brightness = constrain(brightness, 0, 255);

  // 3. Vary LED light intensity using PWM
  analogWrite(ledPin, brightness);

  // 4. Print values to Serial Monitor for observation
  Serial.print("LDR Reading: ");
  Serial.print(ldrValue);
  Serial.print("  |  LED Brightness (PWM): ");
  Serial.println(brightness);

  delay(200);
}


Expected Serial Monitor Output

LDR Automatic LED Brightness Control Started...
LDR Reading: 890  |  LED Brightness (PWM): 33    <-- (Bright room: LED is dim)
LDR Reading: 512  |  LED Brightness (PWM): 127   <-- (Medium light: LED at half brightness)
LDR Reading: 110  |  LED Brightness (PWM): 227   <-- (Hand covering LDR: LED glows brightly)


_____________________________________________________________________________________________________________________________________________________________



                               SLIP 8


Q. 1 Write a Java Program to implement State Pattern for Gumball Machine.
Create instance variable that holds current state from there, we just need to handle all actions, behaviors and state transition that can happen


Complete Java Program (GumballMachineTest.java)

// 1. State Interface defining all possible actions
interface State {
    void insertQuarter();
    void ejectQuarter();
    void turnCrank();
    void dispense();
}

// 2. Context Class: GumballMachine
class GumballMachine {
    // All possible state instances
    State soldOutState;
    State noQuarterState;
    State hasQuarterState;
    State soldState;

    // Instance variable holding the CURRENT state
    State state;
    int count = 0;

    public GumballMachine(int numberGumballs) {
        soldOutState = new SoldOutState(this);
        noQuarterState = new NoQuarterState(this);
        hasQuarterState = new HasQuarterState(this);
        soldState = new SoldState(this);

        this.count = numberGumballs;
        if (numberGumballs > 0) {
            state = noQuarterState;
        } else {
            state = soldOutState;
        }
    }

    // Actions delegated to the current state
    public void insertQuarter() {
        state.insertQuarter();
    }

    public void ejectQuarter() {
        state.ejectQuarter();
    }

    public void turnCrank() {
        state.turnCrank();
        state.dispense(); // Automatically called after turning crank
    }

    // Method to transition to a new state
    public void setState(State state) {
        this.state = state;
    }

    public void releaseBall() {
        System.out.println("A gumball comes rolling out the slot...");
        if (count > 0) {
            count = count - 1;
        }
    }

    public int getCount() {
        return count;
    }

    // Getters for each state object
    public State getSoldOutState() { return soldOutState; }
    public State getNoQuarterState() { return noQuarterState; }
    public State getHasQuarterState() { return hasQuarterState; }
    public State getSoldState() { return soldState; }

    @Override
    public String toString() {
        return "\n[Gumball Machine Status | Inventory: " + count + " gumballs | Current State: " 
                + state.getClass().getSimpleName() + "]\n";
    }
}

// 3. Concrete State 1: NoQuarterState
class NoQuarterState implements State {
    GumballMachine gumballMachine;

    public NoQuarterState(GumballMachine gumballMachine) {
        this.gumballMachine = gumballMachine;
    }

    @Override
    public void insertQuarter() {
        System.out.println("You inserted a quarter.");
        gumballMachine.setState(gumballMachine.getHasQuarterState());
    }

    @Override
    public void ejectQuarter() {
        System.out.println("You haven't inserted a quarter.");
    }

    @Override
    public void turnCrank() {
        System.out.println("You turned, but there's no quarter.");
    }

    @Override
    public void dispense() {
        System.out.println("You need to pay first.");
    }
}

// 4. Concrete State 2: HasQuarterState
class HasQuarterState implements State {
    GumballMachine gumballMachine;

    public HasQuarterState(GumballMachine gumballMachine) {
        this.gumballMachine = gumballMachine;
    }

    @Override
    public void insertQuarter() {
        System.out.println("You can't insert another quarter.");
    }

    @Override
    public void ejectQuarter() {
        System.out.println("Quarter returned.");
        gumballMachine.setState(gumballMachine.getNoQuarterState());
    }

    @Override
    public void turnCrank() {
        System.out.println("You turned the crank...");
        gumballMachine.setState(gumballMachine.getSoldState());
    }

    @Override
    public void dispense() {
        System.out.println("No gumball dispensed.");
    }
}

// 5. Concrete State 3: SoldState
class SoldState implements State {
    GumballMachine gumballMachine;

    public SoldState(GumballMachine gumballMachine) {
        this.gumballMachine = gumballMachine;
    }

    @Override
    public void insertQuarter() {
        System.out.println("Please wait, we're already giving you a gumball.");
    }

    @Override
    public void ejectQuarter() {
        System.out.println("Sorry, you already turned the crank.");
    }

    @Override
    public void turnCrank() {
        System.out.println("Turning twice doesn't get you another gumball!");
    }

    @Override
    public void dispense() {
        gumballMachine.releaseBall();
        if (gumballMachine.getCount() > 0) {
            gumballMachine.setState(gumballMachine.getNoQuarterState());
        } else {
            System.out.println("Oops, out of gumballs!");
            gumballMachine.setState(gumballMachine.getSoldOutState());
        }
    }
}

// 6. Concrete State 4: SoldOutState
class SoldOutState implements State {
    GumballMachine gumballMachine;

    public SoldOutState(GumballMachine gumballMachine) {
        this.gumballMachine = gumballMachine;
    }

    @Override
    public void insertQuarter() {
        System.out.println("You can't insert a quarter, the machine is sold out.");
    }

    @Override
    public void ejectQuarter() {
        System.out.println("You can't eject, you haven't inserted a quarter yet.");
    }

    @Override
    public void turnCrank() {
        System.out.println("You turned, but there are no gumballs.");
    }

    @Override
    public void dispense() {
        System.out.println("No gumball dispensed.");
    }
}

// 7. Main Driver Class
public class GumballMachineTest {
    public static void main(String[] args) {
        // Initialize machine with 2 gumballs
        GumballMachine gumballMachine = new GumballMachine(2);
        System.out.println(gumballMachine);

        // Purchase 1
        gumballMachine.insertQuarter();
        gumballMachine.turnCrank();
        System.out.println(gumballMachine);

        // Test ejecting quarter
        gumballMachine.insertQuarter();
        gumballMachine.ejectQuarter();
        gumballMachine.turnCrank();
        System.out.println(gumballMachine);

        // Purchase 2 (causes machine to become Sold Out)
        gumballMachine.insertQuarter();
        gumballMachine.turnCrank();
        System.out.println(gumballMachine);

        // Try inserting quarter when Sold Out
        gumballMachine.insertQuarter();
    }
}


Expected Output

[Gumball Machine Status | Inventory: 2 gumballs | Current State: NoQuarterState]
You inserted a quarter.
You turned the crank...
A gumball comes rolling out the slot...

[Gumball Machine Status | Inventory: 1 gumballs | Current State: NoQuarterState]
You inserted a quarter.
Quarter returned.
You turned, but there's no quarter.

[Gumball Machine Status | Inventory: 1 gumballs | Current State: NoQuarterState]
You inserted a quarter.
You turned the crank...
A gumball comes rolling out the slot...
Oops, out of gumballs!

[Gumball Machine Status | Inventory: 0 gumballs | Current State: SoldOutState]
You can't insert a quarter, the machine is sold out.



Q.2 Start Raspberry Pi and execute various Linux commands in command terminal window: ls, cd, touch, mv, rm, man, mkdir, rmdir, tar, gzip, cat, more, less, ps, sudo, cron, chown, chgrp, pingetc.


# 1. Directory & File Operations
mkdir test_dir
cd test_dir
touch file1.txt file2.txt
ls -l
mv file1.txt renamed_file.txt
rm file2.txt

# 2. Viewing & Help
echo "Hello Raspberry Pi IoT Practical" > renamed_file.txt
cat renamed_file.txt
more renamed_file.txt
less renamed_file.txt
man ls

# 3. Archiving & Compression
tar -cvf archive.tar renamed_file.txt
gzip archive.tar
ls -l
gunzip archive.tar.gz
tar -xvf archive.tar

# 4. Permissions, Processes, Scheduling & Network
sudo chown pi renamed_file.txt
sudo chgrp pi renamed_file.txt
ls -l renamed_file.txt
ps
crontab -l
ping -c 4 8.8.8.8

# 5. Cleanup
cd ..
rm -rf test_dir
mkdir temp_empty && rmdir temp_empty


_________________________________________________________________________________________________________________________________________________________________


                      
                                 SLIP 9


Q.1 Design simple HR Application using Spring Framework


1. Model / Bean Class (Employee.java)


package com.hr;

public class Employee {
    private int empId;
    private String name;
    private String department;
    private double salary;

    // Default Constructor (required for Setter Injection)
    public Employee() {}

    // Parameterized Constructor (for Constructor Injection)
    public Employee(int empId, String name, String department, double salary) {
        this.empId = empId;
        this.name = name;
        this.department = department;
        this.salary = salary;
    }

    // Getters and Setters
    public int getEmpId() { return empId; }
    public void setEmpId(int empId) { this.empId = empId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }

    public double getSalary() { return salary; }
    public void setSalary(double salary) { this.salary = salary; }

    @Override
    public String toString() {
        return "Employee [ID=" + empId + ", Name=" + name + ", Dept=" + department + ", Salary=â‚¹" + salary + "]";
    }
}


2. Service Class (HRService.java)


package com.hr;

import java.util.List;

public class HRService {
    private String companyName;
    private List<Employee> employeeList;

    // Setter Injection for Company Name
    public void setCompanyName(String companyName) {
        this.companyName = companyName;
    }

    // Setter Injection for List of Employees
    public void setEmployeeList(List<Employee> employeeList) {
        this.employeeList = employeeList;
    }

    public void displayAllEmployees() {
        System.out.println("=== " + companyName + " - HR Employee Directory ===");
        for (Employee emp : employeeList) {
            System.out.println(emp);
        }
    }

    public void findEmployeeById(int id) {
        for (Employee emp : employeeList) {
            if (emp.getEmpId() == id) {
                System.out.println("\nSearch Result Found -> " + emp);
                return;
            }
        }
        System.out.println("\nEmployee with ID " + id + " not found.");
    }
}



3. Spring XML Configuration (beans.xml)

Place this file directly inside your src/ folder (on the classpath).


<?xml version="1.0" encoding="UTF-8"?>
<beans xmlns="http://springframework.org"
       xmlns:xsi="http://w3.org"
       xsi:schemaLocation="http://springframework.org
       http://springframework.org/spring-beans.xsd">

    <!-- Employee Bean 1 using Setter Injection -->
    <bean id="emp1" class="com.hr.Employee">
        <property name="empId" value="101"/>
        <property name="name" value="Aarav Sharma"/>
        <property name="department" value="Software Development"/>
        <property name="salary" value="75000"/>
    </bean>

    <!-- Employee Bean 2 using Constructor Injection -->
    <bean id="emp2" class="com.hr.Employee">
        <constructor-arg value="102"/>
        <constructor-arg value="Priya Deshmukh"/>
        <constructor-arg value="Human Resources"/>
        <constructor-arg value="65000"/>
    </bean>

    <!-- Employee Bean 3 using Setter Injection -->
    <bean id="emp3" class="com.hr.Employee">
        <property name="empId" value="103"/>
        <property name="name" value="Rohan Kulkarni"/>
        <property name="department" value="IoT &amp; Embedded Systems"/>
        <property name="salary" value="82000"/>
    </bean>

    <!-- HRService Bean injecting Company Name and Employee List -->
    <bean id="hrService" class="com.hr.HRService">
        <property name="companyName" value="TechNova Solutions Pvt. Ltd."/>
        <property name="employeeList">
            <list>
                <ref bean="emp1"/>
                <ref bean="emp2"/>
                <ref bean="emp3"/>
            </list>
        </property>
    </bean>

</beans>


4. Main Driver Application (MainApp.java)


package com.hr;

import org.springframework.context.ApplicationContext;
import org.springframework.context.support.ClassPathXmlApplicationContext;

public class MainApp {
    public static void main(String[] args) {
        // Initialize Spring IoC Container from beans.xml
        ApplicationContext context = new ClassPathXmlApplicationContext("beans.xml");

        // Retrieve the HRService bean managed by Spring
        HRService hrService = (HRService) context.getBean("hrService");

        // Execute HR operations
        hrService.displayAllEmployees();
        hrService.findEmployeeById(102);
    }
}


Expected Output

=== TechNova Solutions Pvt. Ltd. - HR Employee Directory ===
Employee [ID=101, Name=Aarav Sharma, Dept=Software Development, Salary=â‚¹75000.0]
Employee [ID=102, Name=Priya Deshmukh, Dept=Human Resources, Salary=â‚¹65000.0]
Employee [ID=103, Name=Rohan Kulkarni, Dept=IoT & Embedded Systems, Salary=â‚¹82000.0]

Search Result Found -> Employee [ID=102, Name=Priya Deshmukh, Dept=Human Resources, Salary=â‚¹65000.0]


Q.2 Write python programs on Pi :
a) Read your name and print Hello message with name
b) Read two numbers and print their sum, difference, product and division.
c) Word and character count of a given string.
d) Area of a given shape (rectangle, triangle and circle) reading shape and appropriate values from standard input.


a) Read your name and print Hello message with name (prog_a.py)


name = input("Enter your name: ")
print(f"Hello, {name}! Welcome to Raspberry Pi Python Programming.")


Sample Output:

Enter your name: Rahul
Hello, Rahul! Welcome to Raspberry Pi Python Programming.



b) Read two numbers and print their sum, difference, product and division (prog_b.py)

python
num1 = float(input("Enter first number: "))
num2 = float(input("Enter second number: "))

print("Sum:", num1 + num2)
print("Difference:", num1 - num2)
print("Product:", num1 * num2)

if num2 != 0:
    print("Division:", num1 / num2)
else:
    print("Division: Error! Cannot divide by zero.")

Sample Output:

Enter first number: 20
Enter second number: 5
Sum: 25.0
Difference: 15.0
Product: 100.0
Division: 4.0

c) Word and character count of a given string (prog_c.py)
python
text = input("Enter a string: ")

# split() breaks the string by whitespace into a list of words
words = text.split()
word_count = len(words)

# Total characters (including spaces) and characters excluding spaces
char_count_with_spaces = len(text)
char_count_no_spaces = len(text.replace(" ", ""))

print("Word count:", word_count)
print("Character count (including spaces):", char_count_with_spaces)
print("Character count (excluding spaces):", char_count_no_spaces)

Sample Output:
Enter a string: Raspberry Pi IoT Lab
Word count: 4
Character count (including spaces): 20
Character count (excluding spaces): 17

________________________________________


d) Area of a given shape (rectangle, triangle, and circle) (prog_d.py)
python
import math

print("Choose a shape: rectangle, triangle, circle")
shape = input("Enter shape name: ").strip().lower()

if shape == "rectangle":
    length = float(input("Enter length: "))
    breadth = float(input("Enter breadth: "))
    area = length * breadth
    print(f"Area of Rectangle: {area:.2f}")

elif shape == "triangle":
    base = float(input("Enter base: "))
    height = float(input("Enter height: "))
    area = 0.5 * base * height
    print(f"Area of Triangle: {area:.2f}")

elif shape == "circle":
    radius = float(input("Enter radius: "))
    area = math.pi * radius * radius
    print(f"Area of Circle: {area:.2f}")

else:
    print("Invalid shape! Please enter rectangle, triangle, or circle.")


Sample Output:
Choose a shape: rectangle, triangle, circle
Enter shape name: circle
Enter radius: 7
Area of Circle: 153.94

________________________________________
Quick Terminal Commands to Run on Raspberry Pi
bash
# Create and edit a file
nano prog_a.py
# Save in nano: Press Ctrl + O, Enter, then Ctrl + X
# Execute the Python 3 program
python3 prog_a.py


___________________________________________________________________________________________________________________________________________________________________



                               SLIP 10


Q.1 Write a Java Program to implement Strategy Pattern for Duck Behavior. Create instance variable that holds current state of Duck from there, we just need to handle all Flying Behaviors and Quack Behavior


Complete Java Program (DuckStrategyTest.java)

// 1. Strategy Interface 1: FlyBehavior
interface FlyBehavior {
    void fly();
}

// Concrete Flying Strategies
class FlyWithWings implements FlyBehavior {
    @Override
    public void fly() {
        System.out.println("I'm flying with wings!");
    }
}

class FlyNoWay implements FlyBehavior {
    @Override
    public void fly() {
        System.out.println("I can't fly.");
    }
}

class FlyRocketPowered implements FlyBehavior {
    @Override
    public void fly() {
        System.out.println("I'm flying with a rocket!");
    }
}

// 2. Strategy Interface 2: QuackBehavior
interface QuackBehavior {
    void quack();
}

// Concrete Quacking Strategies
class Quack implements QuackBehavior {
    @Override
    public void quack() {
        System.out.println("Quack! Quack!");
    }
}

class Squeak implements QuackBehavior {
    @Override
    public void quack() {
        System.out.println("Squeak! Squeak!");
    }
}

class MuteQuack implements QuackBehavior {
    @Override
    public void quack() {
        System.out.println("<< Silence >>");
    }
}

// 3. Context Class: Abstract Duck
abstract class Duck {
    // Instance variables holding current behavior strategies (Composition)
    FlyBehavior flyBehavior;
    QuackBehavior quackBehavior;

    public Duck() {
    }

    public abstract void display();

    // Delegate flying behavior to the strategy object
    public void performFly() {
        flyBehavior.fly();
    }

    // Delegate quacking behavior to the strategy object
    public void performQuack() {
        quackBehavior.quack();
    }

    public void swim() {
        System.out.println("All ducks float, even decoys!");
    }

    // Setter methods to dynamically change behavior at runtime
    public void setFlyBehavior(FlyBehavior fb) {
        this.flyBehavior = fb;
    }

    public void setQuackBehavior(QuackBehavior qb) {
        this.quackBehavior = qb;
    }
}

// 4. Concrete Duck Subclasses
class MallardDuck extends Duck {
    public MallardDuck() {
        quackBehavior = new Quack();
        flyBehavior = new FlyWithWings();
    }

    @Override
    public void display() {
        System.out.println("I'm a real Mallard duck");
    }
}

class RubberDuck extends Duck {
    public RubberDuck() {
        quackBehavior = new Squeak();
        flyBehavior = new FlyNoWay();
    }

    @Override
    public void display() {
        System.out.println("I'm a Rubber duck");
    }
}

class ModelDuck extends Duck {
    public ModelDuck() {
        flyBehavior = new FlyNoWay();
        quackBehavior = new MuteQuack();
    }

    @Override
    public void display() {
        System.out.println("I'm a Model duck");
    }
}

// 5. Main Driver Class
public class DuckStrategyTest {
    public static void main(String[] args) {
        // Test Mallard Duck
        Duck mallard = new MallardDuck();
        mallard.display();
        mallard.performQuack();
        mallard.performFly();

        System.out.println();

        // Test Rubber Duck
        Duck rubberDuck = new RubberDuck();
        rubberDuck.display();
        rubberDuck.performQuack();
        rubberDuck.performFly();

        System.out.println();

        // Test Model Duck with dynamic runtime behavior change
        Duck model = new ModelDuck();
        model.display();
        model.performFly();
        model.performQuack();

        System.out.println("-> Upgrading Model Duck at runtime...");
        model.setFlyBehavior(new FlyRocketPowered());
        model.setQuackBehavior(new Quack());
        model.performFly();
        model.performQuack();
    }
}

Expected Output

I'm a real Mallard duck
Quack! Quack!
I'm flying with wings!

I'm a Rubber duck
Squeak! Squeak!
I can't fly.

I'm a Model duck
I can't fly.
<< Silence >>
-> Upgrading Model Duck at runtime...
I'm flying with a rocket!
Quack! Quack!


Q.2 Write python programs on Pi like: a) Print a name 'n' times, where name and n are read from standard input, using for and while loops. b) Handle Divided by Zero Exception. c) Print current time for 10 times with an interval of10seconds. d) Read a fileline byline and print the word count of each line



a) Print a name 'n' times using for and while loops (prog2_a.py)

python
name = input("Enter your name: ")
n = int(input("Enter how many times to print (n): "))

print("\n--- Using for loop ---")
for i in range(n):
    print(f"{i + 1}. {name}")

print("\n--- Using while loop ---")
count = 0
while count < n:
    print(f"{count + 1}. {name}")
    count += 1

Sample Output:

Enter your name: Sneha
Enter how many times to print (n): 3

--- Using for loop ---
1. Sneha
2. Sneha
3. Sneha

--- Using while loop ---
1. Sneha
2. Sneha
3. Sneha


b) Handle Divided by Zero Exception (prog2_b.py)

python
try:
    numerator = float(input("Enter numerator: "))
    denominator = float(input("Enter denominator: "))
    result = numerator / denominator
    print(f"Result: {result:.2f}")
except ZeroDivisionError:
    print("Error: Division by zero is not allowed! Please enter a non-zero denominator.")
except ValueError:
    print("Error: Invalid input! Please enter numeric values only.")
finally:
    print("Division operation completed.")

Sample Output:

Enter numerator: 25
Enter denominator: 0
Error: Division by zero is not allowed! Please enter a non-zero denominator.
Division operation completed.


c) Print current time 10 times with an interval of 10 seconds (prog2_c.py)

python
import time
from datetime import datetime

print("Printing current time 10 times (every 10 seconds)...")

for i in range(1, 11):
    current_time = datetime.now().strftime("%Y-%m-%d %H:%M:%S")
    print(f"{i}. Current Time: {current_time}")
    if i < 10:
        time.sleep(10)  # Pauses execution for 10 seconds

Sample Output:

Printing current time 10 times (every 10 seconds)...
1. Current Time: 2026-12-02 09:52:10
2. Current Time: 2026-12-02 09:52:20
3. Current Time: 2026-12-02 09:52:30
...
10. Current Time: 2026-12-02 09:53:40


d) Read a file line by line and print the word count of each line (prog2_d.py)

First, create a sample text file in the terminal:
bash
cat > sample.txt << EOF
Welcome to Raspberry Pi
IoT Practical Examination
Python file handling is easy
EOF

Now create and run prog2_d.py:

python
filename = input("Enter file name (e.g., sample.txt): ")

try:
    with open(filename, "r") as file:
        for line_num, line in enumerate(file, start=1):
            words = line.split()
            print(f"Line {line_num}: '{line.strip()}' -> Word Count: {len(words)}")
except FileNotFoundError:
    print(f"Error: The file '{filename}' was not found.")

Sample Output:

Enter file name (e.g., sample.txt): sample.txt
Line 1: 'Welcome to Raspberry Pi' -> Word Count: 4
Line 2: 'IoT Practical Examination' -> Word Count: 3
Line 3: 'Python file handling is easy' -> Word Count: 5


___________________________________________________________________________________________________________________________________________________________________



                                         SLIP 11  


Q.1 Write a java program to implement Adapter pattern to design Heart Model to Beat Model


Complete Java Program (HeartToBeatAdapterTest.java)


// 1. Target Interface: BeatModelInterface (what the DJ Controller / Client expects)
interface BeatModelInterface {
    void initialize();
    void on();
    void off();
    void setBPM(int bpm);
    int getBPM();
}

// 2. Adaptee Interface & Concrete Class: HeartModel (existing incompatible class)
interface HeartModelInterface {
    int getHeartRate();
    void startBeating();
    void stopBeating();
}

class HeartModel implements HeartModelInterface {
    private int heartRate = 72; // Normal resting heart rate in BPM

    @Override
    public int getHeartRate() {
        return heartRate;
    }

    @Override
    public void startBeating() {
        System.out.println("Heart started beating at " + heartRate + " BPM.");
    }

    @Override
    public void stopBeating() {
        System.out.println("Heart stopped beating.");
    }
}

// 3. Adapter Class: Adapts HeartModelInterface to BeatModelInterface
class HeartAdapter implements BeatModelInterface {
    private HeartModelInterface heart;

    // Constructor takes the Adaptee (HeartModel)
    public HeartAdapter(HeartModelInterface heart) {
        this.heart = heart;
    }

    @Override
    public void initialize() {
        System.out.println("HeartAdapter: Initializing heart monitor...");
    }

    @Override
    public void on() {
        heart.startBeating();
    }

    @Override
    public void off() {
        heart.stopBeating();
    }

    // A human heart rate cannot be arbitrarily set like a DJ beat machine
    @Override
    public void setBPM(int bpm) {
        System.out.println("HeartAdapter: Cannot manually override human heart rate to " + bpm + " BPM!");
    }

    // Maps BeatModel's getBPM() to HeartModel's getHeartRate()
    @Override
    public int getBPM() {
        return heart.getHeartRate();
    }
}

// 4. Client Class: BeatController / DJ View that works only with BeatModelInterface
class BeatDisplayClient {
    private BeatModelInterface model;

    public BeatDisplayClient(BeatModelInterface model) {
        this.model = model;
    }

    public void displayBeatStats() {
        model.initialize();
        model.on();
        System.out.println("Current Beats Per Minute (BPM): " + model.getBPM());
        model.setBPM(120); // Attempt to change BPM
        model.off();
    }
}

// 5. Main Driver Class
public class HeartToBeatAdapterTest {
    public static void main(String[] args) {
        // Create the Adaptee (HeartModel)
        HeartModelInterface heartModel = new HeartModel();

        // Wrap HeartModel inside HeartAdapter so it looks like a BeatModelInterface
        BeatModelInterface beatModelAdapter = new HeartAdapter(heartModel);

        // Pass the adapted model to the Client
        BeatDisplayClient client = new BeatDisplayClient(beatModelAdapter);
        client.displayBeatStats();
    }
}


Expected Output

HeartAdapter: Initializing heart monitor...
Heart started beating at 72 BPM.
Current Beats Per Minute (BPM): 72
HeartAdapter: Cannot manually override human heart rate to 120 BPM!
Heart stopped beating.


Q.2 Run some python programs on Pi like
a) Light an LED through Python program
b) Get input from two switches and switch on corresponding LEDs
c) Flash an LED at a given on time and off time cycle, where the two times are taken from a file



a) Light an LED through Python program (led_on.py)

Circuit Connections:
â€¢ LED Anode (+, longer leg) â†’ GPIO 17 (Physical Pin 11) through a 220Î© / 330Î© resistor
â€¢ LED Cathode (-, shorter leg) â†’ GND (Physical Pin 6 or 9)


import RPi.GPIO as GPIO
import time

LED_PIN = 17

GPIO.setmode(GPIO.BCM)
GPIO.setwarnings(False)
GPIO.setup(LED_PIN, GPIO.OUT)

try:
    print("Turning LED ON for 5 seconds...")
    GPIO.output(LED_PIN, GPIO.HIGH)
    time.sleep(5)
    
    print("Turning LED OFF...")
    GPIO.output(LED_PIN, GPIO.LOW)
finally:
    GPIO.cleanup()  # Reset GPIO pins safely



b) Get input from two switches and switch on corresponding LEDs (two_switches_leds.py)

Circuit Connections (using internal Pull-Up resistors):
â€¢ Switch 1: One leg â†’ GPIO 2 (Physical Pin 3), Other leg â†’ GND
â€¢ Switch 2: One leg â†’ GPIO 3 (Physical Pin 5), Other leg â†’ GND
â€¢ LED 1: Anode (+) â†’ GPIO 17 (Physical Pin 11) via 220Î© resistor, Cathode (-) â†’ GND
â€¢ LED 2: Anode (+) â†’ GPIO 27 (Physical Pin 13) via 220Î© resistor, Cathode (-) â†’ GND


import RPi.GPIO as GPIO
import time

SWITCH_1 = 2
SWITCH_2 = 3
LED_1 = 17
LED_2 = 27

GPIO.setmode(GPIO.BCM)
GPIO.setwarnings(False)

# Configure switches as INPUT with internal pull-up resistors (LOW when pressed)
GPIO.setup(SWITCH_1, GPIO.IN, pull_up_down=GPIO.PUD_UP)
GPIO.setup(SWITCH_2, GPIO.IN, pull_up_down=GPIO.PUD_UP)

# Configure LEDs as OUTPUT
GPIO.setup(LED_1, GPIO.OUT)
GPIO.setup(LED_2, GPIO.OUT)

print("Press Switch 1 or Switch 2 (Press Ctrl+C to exit)...")

try:
    while True:
        # Read switch states (GPIO.LOW means switch is pressed)
        if GPIO.input(SWITCH_1) == GPIO.LOW:
            GPIO.output(LED_1, GPIO.HIGH)
            print("Switch 1 Pressed -> LED 1 ON")
        else:
            GPIO.output(LED_1, GPIO.LOW)

        if GPIO.input(SWITCH_2) == GPIO.LOW:
            GPIO.output(LED_2, GPIO.HIGH)
            print("Switch 2 Pressed -> LED 2 ON")
        else:
            GPIO.output(LED_2, GPIO.LOW)

        time.sleep(0.1)  # Small debounce delay
except KeyboardInterrupt:
    print("\nProgram stopped by user.")
finally:
    GPIO.cleanup()



c) Flash an LED at a given ON time and OFF time taken from a file (led_blink_file.py)

First, create a configuration file named timing.txt in the same folder containing the ON time and OFF time in seconds (e.g., 1.5 seconds ON, 0.5 seconds OFF):


cat > timing.txt << EOF
1.5
0.5
EOF


Now create and run led_blink_file.py:

import RPi.GPIO as GPIO
import time

LED_PIN = 17
FILENAME = "timing.txt"

GPIO.setmode(GPIO.BCM)
GPIO.setwarnings(False)
GPIO.setup(LED_PIN, GPIO.OUT)

try:
    # Read ON and OFF durations from the file
    with open(FILENAME, "r") as file:
        lines = file.readlines()
        on_time = float(lines[0].strip())
        off_time = float(lines[1].strip())

    print(f"Flashing LED with ON time = {on_time}s and OFF time = {off_time}s (Press Ctrl+C to stop)...")

    while True:
        GPIO.output(LED_PIN, GPIO.HIGH)
        print("LED ON")
        time.sleep(on_time)

        GPIO.output(LED_PIN, GPIO.LOW)
        print("LED OFF")
        time.sleep(off_time)

except FileNotFoundError:
    print(f"Error: '{FILENAME}' not found. Please create it first.")
except KeyboardInterrupt:
    print("\nBlinking stopped by user.")
finally:
    GPIO.cleanup()


_________________________________________________________________________________________________________________________________________________________________


          
                                    SLIP 12


Q.1 Write a Java Program to implement Decorator Pattern for interface Car to define the assemble() method and then decorate it to Sports car and Luxury Car


Complete Java Program (CarDecoratorTest.java)


// 1. Component Interface
interface Car {
    void assemble();
}

// 2. Concrete Component: BasicCar
class BasicCar implements Car {
    @Override
    public void assemble() {
        System.out.print("Basic Car.");
    }
}

// 3. Abstract Decorator Class
abstract class CarDecorator implements Car {
    protected Car car; // Composition: holds reference to the wrapped Car object

    public CarDecorator(Car c) {
        this.car = c;
    }

    @Override
    public void assemble() {
        this.car.assemble();
    }
}

// 4. Concrete Decorator 1: SportsCar
class SportsCar extends CarDecorator {
    public SportsCar(Car c) {
        super(c);
    }

    @Override
    public void assemble() {
        super.assemble();
        System.out.print(" Adding features of Sports Car.");
    }
}

// 5. Concrete Decorator 2: LuxuryCar
class LuxuryCar extends CarDecorator {
    public LuxuryCar(Car c) {
        super(c);
    }

    @Override
    public void assemble() {
        super.assemble();
        System.out.print(" Adding features of Luxury Car.");
    }
}

// 6. Main Driver Class
public class CarDecoratorTest {
    public static void main(String[] args) {
        // 1. Assemble a Sports Car (BasicCar wrapped with SportsCar)
        System.out.println("--- Assembling Sports Car ---");
        Car sportsCar = new SportsCar(new BasicCar());
        sportsCar.assemble();
        System.out.println("\n");

        // 2. Assemble a Luxury Car (BasicCar wrapped with LuxuryCar)
        System.out.println("--- Assembling Luxury Car ---");
        Car luxuryCar = new LuxuryCar(new BasicCar());
        luxuryCar.assemble();
        System.out.println("\n");

        // 3. Assemble a Car with BOTH Sports and Luxury features (Nested Decorators)
        System.out.println("--- Assembling Sports + Luxury Car ---");
        Car sportsLuxuryCar = new SportsCar(new LuxuryCar(new BasicCar()));
        sportsLuxuryCar.assemble();
        System.out.println();
    }
}


Expected Output

--- Assembling Sports Car ---
Basic Car. Adding features of Sports Car.

--- Assembling Luxury Car ---
Basic Car. Adding features of Luxury Car.

--- Assembling Sports + Luxury Car ---
Basic Car. Adding features of Luxury Car. Adding features of Sports Car.



Q.2 Write a program to sense the available networks using Arduino


Arduino Wi-Fi Scanner Code (WiFi_Scanner.ino)


#include <ESP8266WiFi.h>  // Use #include <WiFi.h> if using an ESP32 board

void setup() {
  Serial.begin(115200);
  Serial.println();

  // Set Wi-Fi to Station (Client) mode and disconnect from any previous network
  WiFi.mode(WIFI_STA);
  WiFi.disconnect();
  delay(100);

  Serial.println("Setup complete. Starting Wi-Fi network scan...");
}

void loop() {
  Serial.println("\nScanning for available Wi-Fi networks...");

  // WiFi.scanNetworks() returns the total number of networks found
  int n = WiFi.scanNetworks();
  Serial.println("Scan complete.");

  if (n == 0) {
    Serial.println("No networks found.");
  } else {
    Serial.print(n);
    Serial.println(" networks found:");

    for (int i = 0; i < n; ++i) {
      // Print Network Index, SSID (Name), and RSSI (Signal Strength)
      Serial.print(i + 1);
      Serial.print(": ");
      Serial.print(WiFi.SSID(i));
      Serial.print(" (");
      Serial.print(WiFi.RSSI(i));
      Serial.print(" dBm)");

      // Check whether the network is Open or Password-Protected
      // Note: For ESP32, replace ENC_TYPE_NONE with WIFI_AUTH_OPEN
      Serial.println((WiFi.encryptionType(i) == ENC_TYPE_NONE) ? " [Open]" : " [Encrypted]");
      delay(10);
    }
  }

  // Wait 5 seconds before scanning again
  delay(5000);
}


Expected Serial Monitor Output (at 115200 baud)

Setup complete. Starting Wi-Fi network scan...

Scanning for available Wi-Fi networks...
Scan complete.
3 networks found:
1: SPPU_Lab_WiFi (-48 dBm) [Encrypted]
2: AndroidAP_9821 (-65 dBm) [Encrypted]
3: Guest_Hotspot (-79 dBm) [Open]


_______________________________________________________________________________________________________________________________________________________________



                                     SLIP 13


Q.1 Write a Java Program to implement an Adapter design pattern in mobile charger. Define two classes â€“ Volt (to measure volts) and Socket (producing constant volts of 120V). Build an adapter that can produce 3 volts, 12 volts and default 120 volts. Implements Adapter pattern using Class Adapter


Complete Java Program (MobileChargerAdapterTest.java)

// 1. Volt Class (Measures volts)
class Volt {
    private int volts;

    public Volt(int v) {
        this.volts = v;
    }

    public int getVolts() {
        return volts;
    }

    public void setVolts(int volts) {
        this.volts = volts;
    }
}

// 2. Adaptee Class: Socket (Produces constant 120V)
class Socket {
    public Volt getVolt() {
        return new Volt(120);
    }
}

// 3. Target Interface: SocketAdapter
interface SocketAdapter {
    Volt get120Volt();
    Volt get12Volt();
    Volt get3Volt();
}

// 4. Class Adapter Implementation (Uses Inheritance: extends Socket, implements SocketAdapter)
class SocketClassAdapterImpl extends Socket implements SocketAdapter {

    @Override
    public Volt get120Volt() {
        return getVolt(); // Inherited directly from Socket class
    }

    @Override
    public Volt get12Volt() {
        Volt v = getVolt();
        return convertVolt(v, 10); // 120V / 10 = 12V
    }

    @Override
    public Volt get3Volt() {
        Volt v = getVolt();
        return convertVolt(v, 40); // 120V / 40 = 3V
    }

    // Helper method to step down voltage
    private Volt convertVolt(Volt v, int divisor) {
        return new Volt(v.getVolts() / divisor);
    }
}

// 5. Client / Driver Class
public class MobileChargerAdapterTest {
    public static void main(String[] args) {
        SocketAdapter sockAdapter = new SocketClassAdapterImpl();

        Volt v3 = sockAdapter.get3Volt();
        Volt v12 = sockAdapter.get12Volt();
        Volt v120 = sockAdapter.get120Volt();

        System.out.println("v3 volts using Class Adapter = " + v3.getVolts() + "V");
        System.out.println("v12 volts using Class Adapter = " + v12.getVolts() + "V");
        System.out.println("v120 volts using Class Adapter = " + v120.getVolts() + "V");
    }
}


Expected Output


v3 volts using Class Adapter = 3V
v12 volts using Class Adapter = 12V
v120 volts using Class Adapter = 120V


Q.2 Write a program to measure the distance using ultrasonic sensor and make LED blink using Arduino.



Circuit Connections (Arduino Uno)

â€¢ Ultrasonic VCC â†’ 5V
â€¢ Ultrasonic GND â†’ GND
â€¢ Ultrasonic Trig â†’ Digital Pin 9
â€¢ Ultrasonic Echo â†’ Digital Pin 10
â€¢ LED Anode (+, longer leg) â†’ Digital Pin 13 (through a 220Î© resistor, or use the onboard LED on Pin 13)
â€¢ LED Cathode (-, shorter leg) â†’ GND

Arduino Code (Ultrasonic_Blink.ino)


// Define pins for HC-SR04 Ultrasonic Sensor and LED
const int trigPin = 9;
const int echoPin = 10;
const int ledPin = 13;

long duration;
int distance;

void setup() {
  pinMode(trigPin, OUTPUT); // Sets trigPin as Output
  pinMode(echoPin, INPUT);  // Sets echoPin as Input
  pinMode(ledPin, OUTPUT);  // Sets ledPin as Output

  Serial.begin(9600);       // Starts Serial Monitor at 9600 baud
}

void loop() {
  // 1. Ensure trigPin is LOW for a clean pulse
  digitalWrite(trigPin, LOW);
  delayMicroseconds(2);

  // 2. Send a 10-microsecond HIGH pulse to trigger ultrasonic burst
  digitalWrite(trigPin, HIGH);
  delayMicroseconds(10);
  digitalWrite(trigPin, LOW);

  // 3. Measure how long echoPin stays HIGH (in microseconds)
  duration = pulseIn(echoPin, HIGH);

  // 4. Calculate one-way distance in centimeters
  // Speed of sound = 0.034 cm/us; divide by 2 for round-trip travel
  distance = duration * 0.034 / 2;

  // 5. Display distance on Serial Monitor
  Serial.print("Distance: ");
  Serial.print(distance);
  Serial.println(" cm");

  // 6. Make LED blink if object is within 20 cm
  if (distance > 0 && distance <= 20) {
    digitalWrite(ledPin, HIGH);
    delay(200);
    digitalWrite(ledPin, LOW);
    delay(200);
  } else {
    digitalWrite(ledPin, LOW);
    delay(300);
  }
}


Expected Serial Monitor Output


Distance: 42 cm
Distance: 28 cm
Distance: 14 cm   <-- (LED starts blinking here)
Distance: 10 cm   <-- (LED continues blinking)

_________________________________________________________________________________________________________________________________________________________________



                   SLIP 14


Q.1 Write a Java Program to implement Command Design Pattern for Command Interface with execute() . Use this to create variety of commands for LightOnCommand, LightOffCommand, GarageDoorUpCommand, StereoOnWithCDComman

Complete Java Program (HomeAutomationCommandTest.java)


// 1. Command Interface
interface Command {
    void execute();
}

// 2. Receiver Classes
class Light {
    public void on() {
        System.out.println("Light is ON");
    }

    public void off() {
        System.out.println("Light is OFF");
    }
}

class GarageDoor {
    public void up() {
        System.out.println("Garage Door is Open (Up)");
    }

    public void down() {
        System.out.println("Garage Door is Closed (Down)");
    }
}

class Stereo {
    public void on() {
        System.out.println("Stereo is ON");
    }

    public void setCD() {
        System.out.println("Stereo is set for CD input");
    }

    public void setVolume(int volume) {
        System.out.println("Stereo volume set to " + volume);
    }
}

// 3. Concrete Command Classes
class LightOnCommand implements Command {
    private Light light;

    public LightOnCommand(Light light) {
        this.light = light;
    }

    @Override
    public void execute() {
        light.on();
    }
}

class LightOffCommand implements Command {
    private Light light;

    public LightOffCommand(Light light) {
        this.light = light;
    }

    @Override
    public void execute() {
        light.off();
    }
}

class GarageDoorUpCommand implements Command {
    private GarageDoor garageDoor;

    public GarageDoorUpCommand(GarageDoor garageDoor) {
        this.garageDoor = garageDoor;
    }

    @Override
    public void execute() {
        garageDoor.up();
    }
}

class StereoOnWithCDCommand implements Command {
    private Stereo stereo;

    public StereoOnWithCDCommand(Stereo stereo) {
        this.stereo = stereo;
    }

    @Override
    public void execute() {
        stereo.on();
        stereo.setCD();
        stereo.setVolume(11);
    }
}

// 4. Invoker Class: SimpleRemoteControl
class SimpleRemoteControl {
    private Command slot;

    public SimpleRemoteControl() {}

    public void setCommand(Command command) {
        this.slot = command;
    }

    public void buttonWasPressed() {
        if (slot != null) {
            slot.execute();
        }
    }
}

// 5. Client / Driver Class
public class HomeAutomationCommandTest {
    public static void main(String[] args) {
        // Create Invoker
        SimpleRemoteControl remote = new SimpleRemoteControl();

        // Create Receivers
        Light light = new Light();
        GarageDoor garageDoor = new GarageDoor();
        Stereo stereo = new Stereo();

        // Create Concrete Command objects
        LightOnCommand lightOn = new LightOnCommand(light);
        LightOffCommand lightOff = new LightOffCommand(light);
        GarageDoorUpCommand garageUp = new GarageDoorUpCommand(garageDoor);
        StereoOnWithCDCommand stereoOnWithCD = new StereoOnWithCDCommand(stereo);

        // Execute each command via the remote control
        System.out.println("--- Testing Home Automation Remote ---");
        
        remote.setCommand(lightOn);
        remote.buttonWasPressed();

        remote.setCommand(lightOff);
        remote.buttonWasPressed();

        remote.setCommand(garageUp);
        remote.buttonWasPressed();

        remote.setCommand(stereoOnWithCD);
        remote.buttonWasPressed();
    }
}



Expected Output


--- Testing Home Automation Remote ---
Light is ON
Light is OFF
Garage Door is Open (Up)
Stereo is ON
Stereo is set for CD input
Stereo volume set to 11


Q.2 Write a program to detects the vibration of an object with sensor using Arduino.



Circuit Connections (Arduino Uno)

â€¢ SW-420 VCC â†’ 5V
â€¢ SW-420 GND â†’ GND
â€¢ SW-420 DO (Digital Output) â†’ Digital Pin 2
â€¢ LED Anode (+, longer leg) â†’ Digital Pin 13 (or use the built-in LED on Pin 13)
â€¢ LED Cathode (-, shorter leg) â†’ GND

Arduino Code (Vibration_Sensor.ino)


// Define pins for SW-420 Vibration Sensor and LED
const int vibPin = 2;   // Digital output pin of SW-420 sensor
const int ledPin = 13;  // Built-in LED pin

void setup() {
  pinMode(vibPin, INPUT);   // Configure sensor pin as INPUT
  pinMode(ledPin, OUTPUT);  // Configure LED pin as OUTPUT

  Serial.begin(9600);       // Initialize Serial Monitor at 9600 baud
  Serial.println("Vibration Detection System Ready...");
}

void loop() {
  // Read the digital value from the vibration sensor
  int vibState = digitalRead(vibPin);

  // SW-420 outputs HIGH (1) when shaken/vibrated, and LOW (0) when steady
  if (vibState == HIGH) {
    Serial.println("ALERT: Vibration Detected!");
    digitalWrite(ledPin, HIGH); // Turn ON LED
    delay(300);                 // Keep LED ON briefly for visibility
  } else {
    Serial.println("Status: Steady (No vibration)");
    digitalWrite(ledPin, LOW);  // Turn OFF LED
  }

  delay(100); // Short delay for stability
}



Expected Serial Monitor Output


Vibration Detection System Ready...
Status: Steady (No vibration)
Status: Steady (No vibration)
ALERT: Vibration Detected!   <-- (LED turns ON when sensor is tapped or shaken)
Status: Steady (No vibration)


________________________________________________________________________________________________________________________________________________________--


 
                                      SLIP 15

Q.1 Write a Java Program to implement Facade Design Pattern for Home Theater


Complete Java Program (HomeTheaterFacadeTest.java)


// 1. Subsystem Classes
class Amplifier {
    public void on() { System.out.println("Amplifier is ON"); }
    public void off() { System.out.println("Amplifier is OFF"); }
    public void setDvd(DvdPlayer dvd) { System.out.println("Amplifier setting DVD player"); }
    public void setSurroundSound() { System.out.println("Amplifier surround sound ON (5 speakers, 1 subwoofer)"); }
    public void setVolume(int level) { System.out.println("Amplifier volume set to " + level); }
}

class DvdPlayer {
    public void on() { System.out.println("DVD Player is ON"); }
    public void off() { System.out.println("DVD Player is OFF"); }
    public void play(String movie) { System.out.println("DVD Player playing \"" + movie + "\""); }
    public void stop() { System.out.println("DVD Player stopped"); }
    public void eject() { System.out.println("DVD Player ejected disc"); }
}

class Projector {
    public void on() { System.out.println("Projector is ON"); }
    public void off() { System.out.println("Projector is OFF"); }
    public void wideScreenMode() { System.out.println("Projector in widescreen mode (16x9 aspect ratio)"); }
}

class TheaterLights {
    public void dim(int level) { System.out.println("Theater Ceiling Lights dimming to " + level + "%"); }
    public void on() { System.out.println("Theater Ceiling Lights ON (100%)"); }
}

class Screen {
    public void down() { System.out.println("Theater Screen going down"); }
    public void up() { System.out.println("Theater Screen going up"); }
}

class PopcornPopper {
    public void on() { System.out.println("Popcorn Popper is ON"); }
    public void pop() { System.out.println("Popcorn Popper popping popcorn!"); }
    public void off() { System.out.println("Popcorn Popper is OFF"); }
}

// 2. Facade Class: Simplifies the complex Home Theater subsystem
class HomeTheaterFacade {
    private Amplifier amp;
    private DvdPlayer dvd;
    private Projector projector;
    private TheaterLights lights;
    private Screen screen;
    private PopcornPopper popper;

    public HomeTheaterFacade(Amplifier amp, DvdPlayer dvd, Projector projector,
                             TheaterLights lights, Screen screen, PopcornPopper popper) {
        this.amp = amp;
        this.dvd = dvd;
        this.projector = projector;
        this.lights = lights;
        this.screen = screen;
        this.popper = popper;
    }

    // Single simplified method to start a movie
    public void watchMovie(String movie) {
        System.out.println("Get ready to watch a movie...");
        popper.on();
        popper.pop();
        lights.dim(10);
        screen.down();
        projector.on();
        projector.wideScreenMode();
        amp.on();
        amp.setDvd(dvd);
        amp.setSurroundSound();
        amp.setVolume(5);
        dvd.on();
        dvd.play(movie);
    }

    // Single simplified method to shut down everything
    public void endMovie() {
        System.out.println("\nShutting movie theater down...");
        popper.off();
        lights.on();
        screen.up();
        projector.off();
        amp.off();
        dvd.stop();
        dvd.eject();
        dvd.off();
    }
}

// 3. Client / Driver Class
public class HomeTheaterFacadeTest {
    public static void main(String[] args) {
        // Instantiate subsystem components
        Amplifier amp = new Amplifier();
        DvdPlayer dvd = new DvdPlayer();
        Projector projector = new Projector();
        TheaterLights lights = new TheaterLights();
        Screen screen = new Screen();
        PopcornPopper popper = new PopcornPopper();

        // Pass subsystems to the Facade
        HomeTheaterFacade homeTheater = new HomeTheaterFacade(amp, dvd, projector, lights, screen, popper);

        // Client interacts only with the simplified Facade interface
        homeTheater.watchMovie("Inception");
        homeTheater.endMovie();
    }
}



Expected Output


Get ready to watch a movie...
Popcorn Popper is ON
Popcorn Popper popping popcorn!
Theater Ceiling Lights dimming to 10%
Theater Screen going down
Projector is ON
Projector in widescreen mode (16x9 aspect ratio)
Amplifier is ON
Amplifier setting DVD player
Amplifier surround sound ON (5 speakers, 1 subwoofer)
Amplifier volume set to 5
DVD Player is ON
DVD Player playing "Inception"

Shutting movie theater down...
Popcorn Popper is OFF
Theater Ceiling Lights ON (100%)
Theater Screen going up
Projector is OFF
Amplifier is OFF
DVD Player stopped
DVD Player ejected disc
DVD Player is OFF


Q.2 Write a program to sense a finger when it is placed on the board Arduino.



Circuit Connections (Arduino Uno)

â€¢ Touch Sensor VCC â†’ 5V
â€¢ Touch Sensor GND â†’ GND
â€¢ Touch Sensor SIG / OUT â†’ Digital Pin 2
â€¢ LED Anode (+, longer leg) â†’ Digital Pin 13 (through a 220Î© resistor, or use the Arduino's built-in LED on Pin 13)
â€¢ LED Cathode (-, shorter leg) â†’ GND

Arduino Code (Finger_Touch_Detection.ino)


// Define pins for Capacitive Touch Sensor and LED
const int touchPin = 2;  // SIG / OUT pin of TTP223 Touch Sensor
const int ledPin = 13;   // Built-in LED pin

void setup() {
  pinMode(touchPin, INPUT);   // Set touch sensor pin as INPUT
  pinMode(ledPin, OUTPUT);    // Set LED pin as OUTPUT

  Serial.begin(9600);         // Initialize Serial Monitor at 9600 baud
  Serial.println("Touch Sensor Ready. Place your finger on the board...");
}

void loop() {
  // Read digital state of the touch sensor
  int touchState = digitalRead(touchPin);

  // TTP223 outputs HIGH (1) when a finger touches the sensor pad, and LOW (0) when removed
  if (touchState == HIGH) {
    Serial.println("Finger Detected on Board!");
    digitalWrite(ledPin, HIGH); // Turn ON LED
  } else {
    Serial.println("No Finger Detected.");
    digitalWrite(ledPin, LOW);  // Turn OFF LED
  }

  delay(200); // Short delay for readable Serial Monitor output
}



Expected Serial Monitor Output


Touch Sensor Ready. Place your finger on the board...
No Finger Detected.
No Finger Detected.
Finger Detected on Board!   <-- (LED turns ON while finger touches the pad)
Finger Detected on Board!
No Finger Detected.

________________________________________________________________________________________________________________________________________________________________


        
                           SLIP 16


Q.1 Write a Java Program to implement Observer Design Pattern for number conversion. Accept a number in Decimal form and represent it in Hexadecimal, Octal and Binary. Change the Number and it reflects in other forms also


Complete Java Program (NumberConversionObserverTest.java)


import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

// 1. Abstract Observer Class
abstract class Observer {
    protected Subject subject;
    public abstract void update();
}

// 2. Subject Class (Holds the Decimal state and notifies Observers)
class Subject {
    private List<Observer> observers = new ArrayList<>();
    private int state;

    public int getState() {
        return state;
    }

    public void setState(int state) {
        this.state = state;
        notifyAllObservers();
    }

    public void attach(Observer observer) {
        observers.add(observer);
    }

    public void notifyAllObservers() {
        for (Observer observer : observers) {
            observer.update();
        }
    }
}

// 3. Concrete Observer 1: Binary
class BinaryObserver extends Observer {
    public BinaryObserver(Subject subject) {
        this.subject = subject;
        this.subject.attach(this);
    }

    @Override
    public void update() {
        System.out.println("Binary String      : " + Integer.toBinaryString(subject.getState()));
    }
}

// 4. Concrete Observer 2: Octal
class OctalObserver extends Observer {
    public OctalObserver(Subject subject) {
        this.subject = subject;
        this.subject.attach(this);
    }

    @Override
    public void update() {
        System.out.println("Octal String       : " + Integer.toOctalString(subject.getState()));
    }
}

// 5. Concrete Observer 3: Hexadecimal
class HexaObserver extends Observer {
    public HexaObserver(Subject subject) {
        this.subject = subject;
        this.subject.attach(this);
    }

    @Override
    public void update() {
        System.out.println("Hexadecimal String : " + Integer.toHexString(subject.getState()).toUpperCase());
    }
}

// 6. Main Driver Class
public class NumberConversionObserverTest {
    public static void main(String[] args) {
        Subject subject = new Subject();

        // Register all three observers with the Subject
        new HexaObserver(subject);
        new OctalObserver(subject);
        new BinaryObserver(subject);

        Scanner scanner = new Scanner(System.in);

        // First decimal number input
        System.out.print("Enter first decimal number: ");
        int num1 = scanner.nextInt();
        System.out.println("Decimal Value      : " + num1);
        subject.setState(num1);

        System.out.println("-----------------------------------");

        // Second decimal number input (demonstrating automatic reflection across observers)
        System.out.print("Enter new decimal number to change state: ");
        int num2 = scanner.nextInt();
        System.out.println("Decimal Value      : " + num2);
        subject.setState(num2);

        scanner.close();
    }
}


Expected Output


Enter first decimal number: 15
Decimal Value      : 15
Hexadecimal String : F
Octal String       : 17
Binary String      : 1111
-----------------------------------
Enter new decimal number to change state: 26
Decimal Value      : 26
Hexadecimal String : 1A
Octal String       : 32
Binary String      : 11010


Q.2 Write a program to connect with the available Wi-Fi using Arduino.


Arduino Wi-Fi Connection Code (WiFi_Connect.ino)


#include <ESP8266WiFi.h>  // Change to #include <WiFi.h> if using an ESP32 board

// Replace with your lab router or mobile hotspot credentials
const char* ssid = "Your_WiFi_SSID";
const char* password = "Your_WiFi_Password";

void setup() {
  // Initialize Serial Monitor at 115200 baud rate
  Serial.begin(115200);
  delay(100);

  Serial.println();
  Serial.print("Connecting to Wi-Fi network: ");
  Serial.println(ssid);

  // Set Wi-Fi mode to Station (Client) mode
  WiFi.mode(WIFI_STA);

  // Initiate connection to the Wi-Fi access point
  WiFi.begin(ssid, password);

  // Wait until connection is established
  while (WiFi.status() != WL_CONNECTED) {
    delay(500);
    Serial.print(".");
  }

  // Print connection details once connected
  Serial.println("\nConnected to Wi-Fi successfully!");
  Serial.print("Assigned IP Address : ");
  Serial.println(WiFi.localIP());
  Serial.print("Signal Strength (RSSI): ");
  Serial.print(WiFi.RSSI());
  Serial.println(" dBm");
}

void loop() {
  // Monitor connection and reconnect automatically if dropped
  if (WiFi.status() != WL_CONNECTED) {
    Serial.println("Wi-Fi disconnected! Reconnecting...");
    WiFi.begin(ssid, password);
    delay(5000);
  }
}


Expected Serial Monitor Output (at 115200 baud)


Connecting to Wi-Fi network: SPPU_Lab_WiFi
......
Connected to Wi-Fi successfully!
Assigned IP Address : 192.168.1.108
Signal Strength (RSSI): -50 dBm


_______________________________________________________________________________________________________________________________________________________________________



                          SLIP 17


Q.1 Write a Java Program to implement Abstract Factory Pattern for Shape interface.


Complete Java Program (AbstractFactoryShapeTest.java)


// 1. Product Interface: Shape
interface Shape {
    void draw();
}

// 2. Concrete Product Classes (Normal Shapes)
class Rectangle implements Shape {
    @Override
    public void draw() {
        System.out.println("Inside Rectangle::draw() method.");
    }
}

class Square implements Shape {
    @Override
    public void draw() {
        System.out.println("Inside Square::draw() method.");
    }
}

// 3. Concrete Product Classes (Rounded Shapes)
class RoundedRectangle implements Shape {
    @Override
    public void draw() {
        System.out.println("Inside RoundedRectangle::draw() method.");
    }
}

class RoundedSquare implements Shape {
    @Override
    public void draw() {
        System.out.println("Inside RoundedSquare::draw() method.");
    }
}

// 4. Abstract Factory Class
abstract class AbstractFactory {
    abstract Shape getShape(String shapeType);
}

// 5. Concrete Factory 1: Creates Normal Shapes
class ShapeFactory extends AbstractFactory {
    @Override
    public Shape getShape(String shapeType) {
        if (shapeType == null) {
            return null;
        }
        if (shapeType.equalsIgnoreCase("RECTANGLE")) {
            return new Rectangle();
        } else if (shapeType.equalsIgnoreCase("SQUARE")) {
            return new Square();
        }
        return null;
    }
}

// 6. Concrete Factory 2: Creates Rounded Shapes
class RoundedShapeFactory extends AbstractFactory {
    @Override
    public Shape getShape(String shapeType) {
        if (shapeType == null) {
            return null;
        }
        if (shapeType.equalsIgnoreCase("RECTANGLE")) {
            return new RoundedRectangle();
        } else if (shapeType.equalsIgnoreCase("SQUARE")) {
            return new RoundedSquare();
        }
        return null;
    }
}

// 7. Factory Producer (Factory of Factories)
class FactoryProducer {
    public static AbstractFactory getFactory(boolean rounded) {
        if (rounded) {
            return new RoundedShapeFactory();
        } else {
            return new ShapeFactory();
        }
    }
}

// 8. Main Driver Class
public class AbstractFactoryShapeTest {
    public static void main(String[] args) {
        // 1. Get Normal Shape Factory
        AbstractFactory shapeFactory = FactoryProducer.getFactory(false);

        Shape shape1 = shapeFactory.getShape("RECTANGLE");
        shape1.draw();

        Shape shape2 = shapeFactory.getShape("SQUARE");
        shape2.draw();

        System.out.println();

        // 2. Get Rounded Shape Factory
        AbstractFactory roundedShapeFactory = FactoryProducer.getFactory(true);

        Shape shape3 = roundedShapeFactory.getShape("RECTANGLE");
        shape3.draw();

        Shape shape4 = roundedShapeFactory.getShape("SQUARE");
        shape4.draw();
    }
}


Expected Output

Inside Rectangle::draw() method.
Inside Square::draw() method.

Inside RoundedRectangle::draw() method.
Inside RoundedSquare::draw() method.


Q.2 Write a program to get temperature notification using Arduino.



Circuit Connections (Arduino Uno)

â€¢ LM35 Pin 1 (VCC / Left pin, flat face towards you) â†’ 5V
â€¢ LM35 Pin 2 (Vout / Middle pin) â†’ Analog Pin A0
â€¢ LM35 Pin 3 (GND / Right pin) â†’ GND
â€¢ LED / Buzzer (+) â†’ Digital Pin 13 (use a 220Î© resistor for an LED)
â€¢ LED / Buzzer (-) â†’ GND

Arduino Code (Temperature_Notification.ino)


// Define pins for LM35 Temperature Sensor and Notification LED/Buzzer
const int tempPin = A0;       // Analog input pin connected to LM35 Vout
const int alertPin = 13;      // Digital output pin for LED or Buzzer
const float threshold = 30.0; // Temperature threshold in Â°C

void setup() {
  pinMode(alertPin, OUTPUT);
  Serial.begin(9600);
  Serial.println("Temperature Notification System Initialized...");
}

void loop() {
  // 1. Read raw analog ADC value (0 to 1023) from LM35
  int rawValue = analogRead(tempPin);

  // 2. Convert raw value to millivolts (5000 mV = 5V reference)
  float milliVolts = (rawValue / 1024.0) * 5000.0;

  // 3. LM35 outputs 10 mV per 1Â°C
  float temperatureC = milliVolts / 10.0;

  // 4. Print temperature to Serial Monitor
  Serial.print("Temperature: ");
  Serial.print(temperatureC);
  Serial.println(" Â°C");

  // 5. Trigger notification if temperature exceeds threshold
  if (temperatureC > threshold) {
    Serial.println("NOTIFICATION: High Temperature Alert!");
    digitalWrite(alertPin, HIGH); // Turn ON LED / Buzzer
  } else {
    digitalWrite(alertPin, LOW);  // Turn OFF LED / Buzzer
  }

  delay(1000); // Read every 1 second
}


Expected Serial Monitor Output


Temperature Notification System Initialized...
Temperature: 26.86 Â°C
Temperature: 28.32 Â°C
Temperature: 31.74 Â°C
NOTIFICATION: High Temperature Alert!


_____________________________________________________________________________________________________________________________________________________________



                                 SLIP 18


Q.1 Write a JAVA Program to implement built-in support (java.util.Observable) Weather station with members temperature, humidity, pressure and methods mesurmentsChanged(), setMesurment(), getTemperature(), getHumidity(), getPressure()


Complete Java Program (WeatherStationObservableTest.java)


import java.util.Observable;
import java.util.Observer;

// 1. Observable (Subject) Class
@SuppressWarnings("deprecation")
class WeatherData extends Observable {
    private float temperature;
    private float humidity;
    private float pressure;

    public WeatherData() {
    }

    // Marks state as changed and notifies all registered observers
    public void measurementsChanged() {
        setChanged();
        notifyObservers();
    }

    // Updates weather readings and triggers notification
    public void setMeasurements(float temperature, float humidity, float pressure) {
        this.temperature = temperature;
        this.humidity = humidity;
        this.pressure = pressure;
        measurementsChanged();
    }

    // Getter methods used by Observers to pull updated values
    public float getTemperature() {
        return temperature;
    }

    public float getHumidity() {
        return humidity;
    }

    public float getPressure() {
        return pressure;
    }
}

// 2. Observer Class
@SuppressWarnings("deprecation")
class CurrentConditionsDisplay implements Observer {
    private float temperature;
    private float humidity;
    private float pressure;

    public CurrentConditionsDisplay(Observable observable) {
        observable.addObserver(this);
    }

    @Override
    public void update(Observable obs, Object arg) {
        if (obs instanceof WeatherData) {
            WeatherData weatherData = (WeatherData) obs;
            this.temperature = weatherData.getTemperature();
            this.humidity = weatherData.getHumidity();
            this.pressure = weatherData.getPressure();
            display();
        }
    }

    public void display() {
        System.out.println("Current Weather -> Temperature: " + temperature + "Â°C | Humidity: " 
                           + humidity + "% | Pressure: " + pressure + " hPa");
    }
}

// 3. Main Driver Class
public class WeatherStationObservableTest {
    public static void main(String[] args) {
        WeatherData weatherData = new WeatherData();
        CurrentConditionsDisplay currentDisplay = new CurrentConditionsDisplay(weatherData);

        System.out.println("--- Weather Station Updates ---");
        weatherData.setMeasurements(29.5f, 62.0f, 1012.5f);
        weatherData.setMeasurements(31.0f, 58.5f, 1010.8f);
        weatherData.setMeasurements(27.2f, 76.0f, 1008.2f);
    }
}



Expected Output


--- Weather Station Updates ---
Current Weather -> Temperature: 29.5Â°C | Humidity: 62.0% | Pressure: 1012.5 hPa
Current Weather -> Temperature: 31.0Â°C | Humidity: 58.5% | Pressure: 1010.8 hPa
Current Weather -> Temperature: 27.2Â°C | Humidity: 76.0% | Pressure: 1008.2 hPa


Q.2 Write a program for LDR to vary the light intensity of LED using Arduino.



Circuit Connections (Arduino Uno)

â€¢ LDR Voltage Divider:
	â€¢ One leg of LDR â†’ 5V
	â€¢ Second leg of LDR â†’ Analog Pin A0 AND one leg of a 10kÎ© resistor
	â€¢ Second leg of 10kÎ© resistor â†’ GND
â€¢ LED (PWM Pin):
	â€¢ LED Anode (+, longer leg) â†’ PWM Digital Pin 9 (marked with ~9) through a 220Î© resistor
	â€¢ LED Cathode (-, shorter leg) â†’ GND

Arduino Code (LDR_LED_Intensity.ino)


// Define pins for LDR sensor and PWM LED
const int ldrPin = A0;  // Analog input pin connected to LDR voltage divider
const int ledPin = 9;   // PWM output pin (~9) connected to LED

void setup() {
  pinMode(ledPin, OUTPUT);
  Serial.begin(9600);
  Serial.println("LDR LED Light Intensity Control Started...");
}

void loop() {
  // 1. Read raw analog light intensity from LDR (0 = dark, 1023 = bright)
  int ldrValue = analogRead(ldrPin);

  // 2. Map 10-bit analog input (0-1023) to 8-bit PWM output (255-0)
  // Inverse mapping makes the LED glow brighter as ambient light decreases
  int brightness = map(ldrValue, 0, 1023, 255, 0);
  brightness = constrain(brightness, 0, 255);

  // 3. Adjust LED light intensity using PWM
  analogWrite(ledPin, brightness);

  // 4. Print values to Serial Monitor
  Serial.print("LDR Reading: ");
  Serial.print(ldrValue);
  Serial.print("  |  LED Brightness (PWM): ");
  Serial.println(brightness);

  delay(200);
}


Expected Serial Monitor Output


LDR LED Light Intensity Control Started...
LDR Reading: 880  |  LED Brightness (PWM): 35    <-- (Bright room: LED is dim)
LDR Reading: 510  |  LED Brightness (PWM): 128   <-- (Medium light: LED at half brightness)
LDR Reading: 105  |  LED Brightness (PWM): 229   <-- (Dark / covered LDR: LED is bright)


_____________________________________________________________________________________________________________________________________________________________



                        SLIP 19


Q.1 Write a Java Program to implement Factory method for Pizza Store with createPizza(), orederPizza(), prepare(), Bake(), cut(), box(). Use this to create variety of pizzaâ€™s like NyStyleCheesePizza, ChicagoStyleCheesePizza etc.


Complete Java Program (PizzaFactoryMethodTest.java)


// 1. Abstract Product Class
abstract class Pizza {
    protected String name;

    public void prepare() {
        System.out.println("Preparing " + name);
    }

    public void bake() {
        System.out.println("Baking " + name + " for 25 minutes at 350Â°F");
    }

    public void cut() {
        System.out.println("Cutting " + name + " into diagonal slices");
    }

    public void box() {
        System.out.println("Placing " + name + " in official PizzaStore box");
    }

    public String getName() {
        return name;
    }
}

// 2. Concrete Product Classes (NY Style)
class NYStyleCheesePizza extends Pizza {
    public NYStyleCheesePizza() {
        name = "NY Style Sauce and Cheese Pizza";
    }
}

class NYStyleVeggiePizza extends Pizza {
    public NYStyleVeggiePizza() {
        name = "NY Style Veggie Pizza";
    }
}

// 3. Concrete Product Classes (Chicago Style)
class ChicagoStyleCheesePizza extends Pizza {
    public ChicagoStyleCheesePizza() {
        name = "Chicago Style Deep Dish Cheese Pizza";
    }

    @Override
    public void cut() {
        System.out.println("Cutting " + name + " into square slices");
    }
}

class ChicagoStyleVeggiePizza extends Pizza {
    public ChicagoStyleVeggiePizza() {
        name = "Chicago Style Deep Dish Veggie Pizza";
    }

    @Override
    public void cut() {
        System.out.println("Cutting " + name + " into square slices");
    }
}

// 4. Abstract Creator Class
abstract class PizzaStore {

    public Pizza orderPizza(String type) {
        Pizza pizza = createPizza(type);

        if (pizza != null) {
            pizza.prepare();
            pizza.bake();
            pizza.cut();
            pizza.box();
        } else {
            System.out.println("Sorry, requested pizza type is not available.");
        }

        return pizza;
    }

    // Factory Method implemented by concrete store subclasses
    protected abstract Pizza createPizza(String type);
}

// 5. Concrete Creator Classes
class NYPizzaStore extends PizzaStore {
    @Override
    protected Pizza createPizza(String type) {
        if (type.equalsIgnoreCase("cheese")) {
            return new NYStyleCheesePizza();
        } else if (type.equalsIgnoreCase("veggie")) {
            return new NYStyleVeggiePizza();
        }
        return null;
    }
}

class ChicagoPizzaStore extends PizzaStore {
    @Override
    protected Pizza createPizza(String type) {
        if (type.equalsIgnoreCase("cheese")) {
            return new ChicagoStyleCheesePizza();
        } else if (type.equalsIgnoreCase("veggie")) {
            return new ChicagoStyleVeggiePizza();
        }
        return null;
    }
}

// 6. Main Driver Class
public class PizzaFactoryMethodTest {
    public static void main(String[] args) {
        PizzaStore nyStore = new NYPizzaStore();
        PizzaStore chicagoStore = new ChicagoPizzaStore();

        System.out.println("--- Ordering NY Style Cheese Pizza ---");
        Pizza nyPizza = nyStore.orderPizza("cheese");
        System.out.println("Customer received: " + nyPizza.getName() + "\n");

        System.out.println("--- Ordering Chicago Style Cheese Pizza ---");
        Pizza chicagoPizza = chicagoStore.orderPizza("cheese");
        System.out.println("Customer received: " + chicagoPizza.getName());
    }
}



Expected Output


--- Ordering NY Style Cheese Pizza ---
Preparing NY Style Sauce and Cheese Pizza
Baking NY Style Sauce and Cheese Pizza for 25 minutes at 350Â°F
Cutting NY Style Sauce and Cheese Pizza into diagonal slices
Placing NY Style Sauce and Cheese Pizza in official PizzaStore box
Customer received: NY Style Sauce and Cheese Pizza

--- Ordering Chicago Style Cheese Pizza ---
Preparing Chicago Style Deep Dish Cheese Pizza
Baking Chicago Style Deep Dish Cheese Pizza for 25 minutes at 350Â°F
Cutting Chicago Style Deep Dish Cheese Pizza into square slices
Placing Chicago Style Deep Dish Cheese Pizza in official PizzaStore box
Customer received: Chicago Style Deep Dish Cheese Pizza



Q.2 Start Raspberry Pi and Execute various Linux commands in command terminal window: ls, cd, touch, mv, rm, man, mkdir, rmdir, tar, gzip, cat, more, less, ps, sudo, cron, chown, chgrp, pingetc. 


All-in-One Terminal Demo Script (Quick Execution in Lab)

# 1. Create folder, navigate, create & rename files
mkdir sppu_iot
cd sppu_iot
touch file1.txt file2.txt
ls -l
mv file1.txt notes.txt
rm file2.txt

# 2. Write and inspect file content
echo "S.Y.M.Sc Computer Science IoT Practical" > notes.txt
cat notes.txt
more notes.txt
less notes.txt
man touch

# 3. Archive and compress
tar -cvf notes.tar notes.txt
gzip notes.tar
ls -l
gunzip notes.tar.gz
tar -xvf notes.tar

# 4. Ownership, processes, cron & network test
sudo chown pi notes.txt
sudo chgrp pi notes.txt
ls -l notes.txt
ps
crontab -l
ping -c 3 google.com

# 5. Cleanup
cd ..
rm -rf sppu_iot


_________________________________________________________________________________________________________________________________________________________________



                                  SLIP 20


Q.1 Write a Java Program to implement I/O Decorator for converting uppercase letters to lower case letters.

Complete Java Program (LowerCaseDecoratorTest.java)

import java.io.BufferedInputStream;
import java.io.ByteArrayInputStream;
import java.io.FilterInputStream;
import java.io.IOException;
import java.io.InputStream;

// 1. Concrete Decorator Class extending FilterInputStream (Abstract Decorator)
class LowerCaseInputStream extends FilterInputStream {

    public LowerCaseInputStream(InputStream in) {
        super(in);
    }

    // Override single-byte read() to convert uppercase characters to lowercase
    @Override
    public int read() throws IOException {
        int c = super.read();
        return (c == -1 ? c : Character.toLowerCase((char) c));
    }

    // Override byte-array read() to convert chunks of characters to lowercase
    @Override
    public int read(byte[] b, int offset, int len) throws IOException {
        int result = super.read(b, offset, len);
        for (int i = offset; i < offset + result; i++) {
            b[i] = (byte) Character.toLowerCase((char) b[i]);
        }
        return result;
    }
}

// 2. Main Driver Class
public class LowerCaseDecoratorTest {
    public static void main(String[] args) {
        String inputString = "S.Y.M.SC COMPUTER SCIENCE - DECORATOR DESIGN PATTERN IN JAVA!";
        int c;

        try {
            // Wrap ByteArrayInputStream -> BufferedInputStream -> LowerCaseInputStream
            InputStream in = new LowerCaseInputStream(
                                new BufferedInputStream(
                                    new ByteArrayInputStream(inputString.getBytes())
                                )
                             );

            System.out.println("Original Input  : " + inputString);
            System.out.print("Decorated Output: ");

            while ((c = in.read()) >= 0) {
                System.out.print((char) c);
            }
            System.out.println();

            in.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}


Expected Output


Original Input  : S.Y.M.SC COMPUTER SCIENCE - DECORATOR DESIGN PATTERN IN JAVA!
Decorated Output: s.y.m.sc computer science - decorator design pattern in java!


Q.2 Write python programs on Pi like:
a) Read your name and print Hello message with name
b) Read two numbers and print their sum, difference, product and division.
c) Word and character count of a given string.
d) Area of a given shape (rectangle, triangle and circle) reading shape and appropriate values from standard input.



a) Read your name and print Hello message with name (prog_a.py)

python
name = input("Enter your name: ")
print(f"Hello, {name}! Welcome to Raspberry Pi Python Programming.")

Sample Output:

Enter your name: Amit
Hello, Amit! Welcome to Raspberry Pi Python Programming.


b) Read two numbers and print their sum, difference, product and division (prog_b.py)

python
num1 = float(input("Enter first number: "))
num2 = float(input("Enter second number: "))

print("Sum       :", num1 + num2)
print("Difference:", num1 - num2)
print("Product   :", num1 * num2)

if num2 != 0:
    print("Division  :", num1 / num2)
else:
    print("Division  : Error! Cannot divide by zero.")

Sample Output:

Enter first number: 15
Enter second number: 3
Sum       : 18.0
Difference: 12.0
Product   : 45.0
Division  : 5.0


c) Word and character count of a given string (prog_c.py)

python
text = input("Enter a string: ")

# split() splits by whitespace into a list of words
word_count = len(text.split())

# Character counts (with and without spaces)
char_with_spaces = len(text)
char_without_spaces = len(text.replace(" ", ""))

print("Word Count                        :", word_count)
print("Character Count (including spaces):", char_with_spaces)
print("Character Count (excluding spaces):", char_without_spaces)

Sample Output:

Enter a string: SPPU Computer Science Lab
Word Count                        : 4
Character Count (including spaces): 25
Character Count (excluding spaces): 22


d) Area of a given shape (rectangle, triangle, and circle) (prog_d.py)

python
import math

print("Available shapes: rectangle, triangle, circle")
shape = input("Enter shape name: ").strip().lower()

if shape == "rectangle":
    length = float(input("Enter length: "))
    breadth = float(input("Enter breadth: "))
    area = length * breadth
    print(f"Area of Rectangle: {area:.2f}")

elif shape == "triangle":
    base = float(input("Enter base: "))
    height = float(input("Enter height: "))
    area = 0.5 * base * height
    print(f"Area of Triangle: {area:.2f}")

elif shape == "circle":
    radius = float(input("Enter radius: "))
    area = math.pi * radius * radius
    print(f"Area of Circle: {area:.2f}")

else:
    print("Invalid shape! Please enter rectangle, triangle, or circle.")

Sample Output:

Available shapes: rectangle, triangle, circle
Enter shape name: triangle
Enter base: 10
Enter height: 5
Area of Triangle: 25.00
