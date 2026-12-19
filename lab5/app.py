from flask import Flask, request, jsonify

# Define the Flask app
app = Flask(__name__)

subscribers = {}
subject = ""


@app.route("/", methods=["GET"])
def home():
    return "Hello from Flask!"

# Windows> curl.exe -X POST -H "Content-Type: application/json" -d "{\"name\":\"Alice\",\"URI\":\"http://good.site.com\"}" http://localhost:5000/add-subscriber
@app.route("/add-subscriber", methods=["POST"])
def add_subscriber():
    data = request.get_json(silent=True) or {}
    name = data.get("name")
    uri = data.get("URI")

    if not name or not uri:
        return jsonify({"error": "Both name and URI are required"}), 400

    subscribers[name] = uri
    print(f"You entered: Name={name}, Address={uri}")

    return jsonify({
        "message": f"You sent name: {name} and address: {uri}"
    }), 200


@app.route("/delete-subscriber", methods=["DELETE"])
def delete_subscriber():
    data = request.get_json(silent=True) or {}
    name = data.get("name")

    if not name:
        return jsonify({"error": "Subscriber name is required"}), 400

    if name not in subscribers:
        return jsonify({"message": f"Subscriber {name} not found"}), 404

    del subscribers[name]
    return jsonify({"message": f"Subscriber {name} deleted"}), 200


@app.route("/list-subscribers", methods=["GET"])
def list_subscribers():
    return jsonify(subscribers), 200


@app.route("/update-and-notify", methods=["POST"])
def update_and_notify():
    global subject

    data = request.get_json(silent=True) or {}
    new_subject = data.get("subject-update")

    if not new_subject:
        return jsonify({"error": "Subject update is required"}), 400

    subject = new_subject
    print(f"You updated the subject to: {subject}")

    for name, uri in subscribers.items():
        print(f"Notifying {name} at {uri} of the new subject: {subject}")

    return jsonify({"message": f"You updated subject to: {subject}"}), 200


if __name__ == "__main__":
    app.run(host="0.0.0.0", port=5000, debug=True)
