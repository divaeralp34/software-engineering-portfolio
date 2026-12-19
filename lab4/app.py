
from flask import Flask, request, jsonify

app = Flask(__name__)


def home():
    return "Hello from Flask!"


@app.route('/', methods=['GET'])
def root():
    print("Hello at the root")
    return jsonify({'main endpoint': 'Ack'})

@app.route('/greeting', methods=['GET'])
def greeting():
    data = request.json
    name = data.get('name')
    return jsonify({'message': f'Hello {name}'})

# Windows> curl.exe
@app.route('/submit', methods=['POST'])
def submit():
    data = request.json
    name = data.get('name')
    address = data.get('address')

    print(f"You entered: Name={name}, Address={address}")
    return jsonify({
        'message': f'You sent name: {name} and address: {address}'
    })

# Find the prime factors of an integer
def trial_division(n):
    factors = []

    while n % 2 == 0:
        factors.append(2)
        n //= 2

    p = 3
    while p * p <= n:
        while n % p == 0:
            factors.append(p)
            n //= p
        p += 2

    if n > 1:
        factors.append(n)

    return factors


# New endpoint for Lab 4
@app.route('/factors', methods=['POST'])
def factors():
    data = request.get_json(silent=True)

    if not isinstance(data, dict) or 'inINT' not in data:
        return jsonify({'error': 'Please provide an integer named inINT'}), 400

    n = data['inINT']

    # Reject booleans and non integer values
    if isinstance(n, bool) or not isinstance(n, int) or n < 2:
        return jsonify({'error': 'inINT must be an integer greater than 1'}), 400

    result = trial_division(n)

    # Prime numbers return [inINT].
    if len(result) > 1:
        result.insert(0, 1)

    return jsonify(result)


if __name__ == '__main__':
    app.run(host='0.0.0.0', port=5000, debug=True)
