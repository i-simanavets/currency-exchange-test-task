from flask import Flask, jsonify, request
import random
import time

app = Flask(__name__)

# Available currencies
CURRENCIES = ["USD", "EUR", "GBP", "JPY", "CHF", "CAD", "AUD", "NZD", "CNY", "INR"]

def generate_random_rates(base_currency):
    """Generate random exchange rates for all currencies"""
    rates = {}
    
    # Base rates (slightly different from provider-1)
    base_rates = {
        "USD": 1.0,
        "EUR": 0.91,
        "GBP": 0.78,
        "JPY": 148.80,
        "CHF": 0.87,
        "CAD": 1.35,
        "AUD": 1.52,
        "NZD": 1.64,
        "CNY": 7.22,
        "INR": 83.00
    }
    
    # Get base value
    base_value = base_rates.get(base_currency, 1.0)
    
    for currency in CURRENCIES:
        if currency != base_currency:
            # Calculate rate and add random variation (+/- 3%)
            rate = base_rates[currency] / base_value
            variation = random.uniform(0.97, 1.03)
            rates[currency] = round(rate * variation, 6)
    
    return rates

@app.route('/api/rates', methods=['GET'])
def get_rates():
    """Get exchange rates for a base currency"""
    base_currency = request.args.get('base', 'USD').upper()
    
    if base_currency not in CURRENCIES:
        return jsonify({
            "success": False,
            "error": f"Currency {base_currency} not supported"
        }), 400
    
    rates = generate_random_rates(base_currency)
    
    return jsonify({
        "success": True,
        "timestamp": int(time.time()),
        "base": base_currency,
        "rates": rates,
        "provider": "mock-provider-2"
    })

@app.route('/health', methods=['GET'])
def health():
    """Health check endpoint"""
    return jsonify({"status": "healthy", "provider": "mock-provider-2"}), 200

if __name__ == '__main__':
    app.run(host='0.0.0.0', port=8082, debug=False)
