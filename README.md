## Assignment

In an ongoing push to make the world greener, Fastned is investing in solar power plants to provide energy to our
charging stations. While planning ahead, Fastned has the need to build a web-service that enables them to
simulate the output of all the solar power plants over a given period of time.

The following facts define the basis of the model:

* Each solar power plant produces an optimal power output of 20 * (1 - (D/365 * 0,005)) kW (D = age in days of the power plant).
* Every solar power plant produces the same output at a given age.
* Each year has 1550 hours of sun with varying intensities. However, to simplify our calculations it is considered that each year has 1000 hours of full sun.
* The output of a solar power plant can be calculated using the full sun hours, during which the solar power plant is expected to produce its optimal power output.
* A solar power plant is considered to have age = 0 on the day of its creation.
* A solar power plant has a set-up time of 2 months. It will begin delivering energy 60 days after it is created. 
* A solar power plant breaks down 25 years after its set-up is complete.

## The Stories

### FAST-1: As a construction manager, I want to be able to upload a file with a list of power plants, so I know how much energy will be produced with that network in a span of T days.

It should be possible to upload a JSON file and specify the number of `T` days for which to return an applicable response.

**POST** /solar-simulator/upload: Which returns an appropriate HTTP status code

**Input network.json:**
```json
[
  {
    "name": "Power plant 1",
    "age": 854
  },
  {
    "name": "Power plant 2",
    "age": 473
  }
]
```

**Response:**
```json
{
  "produced-kwh": <value>,
  "network": [
    { "name": "Power plant 1", "age": <age at T days> },
    { "name": "Power plant 2", "age": <age at T days> }
  ]
}
```
Observation:
>`T` days is considered as the number of days from today (inclusive) until today + `T` days (exclusive).
>
>Calculation on 2024-01-01 with `T = 2` is the amount of energy delivered between `2024-01-01` & `2024-01-02`

### FAST-2: As a user, I want to be able to load a network of power plants into the application using an HTTP POST request.

Post the current state of the power plant network, clearing all previous state.

**POST** /solar-simulator/load: Which returns HTTP Status Code 205 (Reset Content)

Request:
```json
[
  {
    "name": "Power plant 1",
    "age": 854
  },
  {
    "name": "Power plant 2",
    "age": 473
  }
]
```
Response: Status Code 205

### FAST-3: As a user, I want to be able to query the network's output and its state as time progresses.

Query the output of all existing power plants.

**GET** /solar-simulator/output/T: 

Response:
```json
{
  "total-output-in-kwh": <output>
}
```

Query the state of the network.

**GET** /solar-simulator/network/T: Which returns a result of your network at T days
```json
[
  {
    "name": "Power plant 1",
    "age": <age>,
    "output-in-kwh": <output>
  },
  {
    "name": "Power plant 2",
    "age": <age>,
    "output-in-kwh": <output>
  }
]
```
